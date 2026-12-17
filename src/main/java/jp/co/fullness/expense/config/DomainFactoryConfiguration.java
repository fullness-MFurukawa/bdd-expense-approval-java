package jp.co.fullness.expense.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

import jp.co.fullness.expense.domain.factory.DomainFactory;

/**
 * {@link DomainFactory} が付いた Factory の実装を、Spring に登録する（D-094）。
 */
@Configuration
@ComponentScan(basePackages = "jp.co.fullness.expense.domain", useDefaultFilters = false,
		includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = DomainFactory.class))
public class DomainFactoryConfiguration {
}
