package jp.co.fullness.expense.domain.service;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * ドメインサービスであることを表す。
 *
 * <p>Spring に依存しない。Spring への登録は、ドメイン層の外の設定（DomainServiceConfiguration）が行う（D-045）。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface DomainService {
}
