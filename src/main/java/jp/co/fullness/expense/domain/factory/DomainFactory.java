package jp.co.fullness.expense.domain.factory;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Factory の実装であることを表す。
 *
 * <p>Spring に依存しない。Spring への登録は、ドメイン層の外の設定（DomainFactoryConfiguration）が行う（D-094）。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface DomainFactory {
}
