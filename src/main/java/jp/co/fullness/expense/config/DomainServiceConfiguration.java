package jp.co.fullness.expense.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

import jp.co.fullness.expense.domain.service.DomainService;

/**
 * {@link DomainService} が付いたドメインサービスを、Spring に登録する（D-045）。
 */
@Configuration
@ComponentScan(basePackages = "jp.co.fullness.expense.domain", useDefaultFilters = false,
		includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = DomainService.class))
public class DomainServiceConfiguration {
}
