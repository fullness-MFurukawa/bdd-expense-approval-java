package jp.co.fullness.expense.steps.common;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.context.annotation.Primary;

/**
 * シナリオの中で日付を設定できる時計（D-048）。
 *
 * <p>アプリケーションの時計に代えて使用する。タイムゾーンは、アプリケーションの時計と同じ Asia/Tokyo とする（D-061）。
 */
@Primary
public class TestClock extends Clock {

	private static final ZoneId ZONE = ZoneId.of("Asia/Tokyo");

	private volatile Instant instant = Instant.now();

	/**
	 * 今日の日付を設定する。時刻は、その日の始まりとする。
	 */
	public void setToday(LocalDate today) {
		this.instant = today.atStartOfDay(ZONE).toInstant();
	}

	@Override
	public ZoneId getZone() {
		return ZONE;
	}

	@Override
	public Clock withZone(ZoneId zone) {
		return Clock.fixed(instant, zone);
	}

	@Override
	public Instant instant() {
		return instant;
	}
}
