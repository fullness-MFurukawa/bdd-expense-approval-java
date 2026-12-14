package jp.co.fullness.expense.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 時計を登録する。今日の日付は、この時計から取得する（D-048）。
 *
 * <p>タイムゾーンは Asia/Tokyo に固定し、サーバーの既定のタイムゾーンには依存させない（D-061）。
 */
@Configuration
public class ClockConfiguration {

	/** 今日の日付を判定するタイムゾーン */
	private static final ZoneId ZONE = ZoneId.of("Asia/Tokyo");

	@Bean
	public Clock clock() {
		return Clock.system(ZONE);
	}
}
