package dev.constructive.eo
package spark

import scala.quoted.*
import scala.quoted.Expr as QuotedExpr // hearth's `Expr` shadows it inside the macro class
import scala.reflect.ClassTag

import dev.constructive.eo.generics.HearthMacro
import org.apache.spark.sql.Row
import org.apache.spark.sql.catalyst.encoders.{AgnosticEncoder, Codec}
import org.apache.spark.sql.catalyst.expressions.GenericRow

/** Quoted-macro implementation behind [[SparkEncoders.derived]]. */
private[spark] object SparkEncodersMacro:

  def derivedImpl[T: Type](using q: Quotes): Expr[AgnosticEncoder[T]] =
    new HearthEncoderMacro(q).derive[T]

/** Hearth-backed encoder derivation: `CaseClass.parse` lists the fields, `caseFieldValuesAt` reads
  * them for `encode`, and `construct[Id]` calls the primary constructor for `decode` — `new T(...)`
  * straight from the row, with no `Mirror` and no intermediate `Product`. A NULL struct travels
  * through the codec as `null` both ways (Spark's NULL, not a missed optic focus).
  */
final private class HearthEncoderMacro(q: Quotes) extends HearthMacro(q):

  import quotes.reflect.*

  def derive[T](using Type[T]): Expr[AgnosticEncoder[T]] =
    val cc = CaseClass.parse[T].toEither match
      case Right(cc)    => cc
      case Left(reason) => fail[T](s"$reason — expected a case class")
    val tTpe = TypeRepr.of[T].dealiasKeepOpaques
    // One struct field per constructor parameter, named by the parameter.
    val fields: List[Expr[(String, AgnosticEncoder[?])]] = tTpe.typeSymbol.caseFields.map { f =>
      tTpe.memberType(f).asType match
        case '[a] =>
          val e = QuotedExpr.summon[AgnosticEncoder[a]].getOrElse {
            fail[T](s"no AgnosticEncoder[${Type.prettyPrint[a]}] for field '${f.name}'")
          }
          '{ (${ QuotedExpr(f.name) }, $e) }
    }

    val classTag = QuotedExpr.summon[ClassTag[T]].getOrElse(fail[T]("no ClassTag"))

    // The codec is ONE class of its own (an anonymous class at the call site), not two lambdas:
    // the eager bridge ships encoders to the server, and a lambda is deserialized through its
    // enclosing class, which would drag everything that class references along with it.
    '{
      SparkEncoders.product[T](
        $classTag,
        ${ QuotedExpr.ofList(fields) },
        new Codec[T, Row]:
          def encode(in: T): Row =
            if (in: T | Null) == null then null.asInstanceOf[Row]
            else new GenericRow(${ reads(cc, '{ in }) })
          def decode(out: Row): T =
            if (out: Row | Null) == null then null.asInstanceOf[T] else ${ construct(cc, '{ out }) }
      )
    }

  /** The field values of `in`, declaration order, stored into one fresh array: one store per field.
    * Not `Array[Any](values*)`: built from macro varargs, that compiles to an `ArraySeq` around one
    * array, copied into a second through `ClassTag.Any`. (`Row.fromSeq` would copy a `Seq` through
    * an `ArrayBuilder` on every row — half the server's CPU in the eager bridge benchmark.)
    */
  private def reads[T: Type](cc: CaseClass[T], in: Expr[T]): Expr[Array[Any]] =
    val values = cc.caseFieldValuesAt(in).values.toList.map { v =>
      import v.{Underlying as F, value as fe}
      '{ $fe: Any }
    }
    '{
      val arr = new Array[Any](${ QuotedExpr(values.length) })
      ${
        QuotedExpr.block(
          values.zipWithIndex.map((v, i) => '{ arr(${ QuotedExpr(i) }) = $v }),
          '{ arr },
        )
      }
    }

  /** `new T(...)` from the field values in `row`, by declaration position. */
  private def construct[T: Type](cc: CaseClass[T], row: Expr[Row]): Expr[T] =
    val names: List[String] = cc.caseFields.map(_.name)
    val built: Id[Option[Expr[T]]] = cc.construct[Id] { (param: Parameter) =>
      import param.tpe.Underlying as P
      val i = QuotedExpr(names.indexOf(param.name))
      Existential[Expr, P]('{ $row.get($i).asInstanceOf[P] }): Expr_??
    }
    built.getOrElse(fail[T]("cannot call the primary constructor"))

  private def fail[T: Type](reason: String): Nothing =
    report.errorAndAbort(s"SparkEncoders.derived[${Type.prettyPrint[T]}]: $reason")
