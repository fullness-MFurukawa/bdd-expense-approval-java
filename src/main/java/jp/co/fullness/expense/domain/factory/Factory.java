package jp.co.fullness.expense.domain.factory;

/**
 * 組み立ての元になる値から、集約を組み立てる（domain.md「経費申請の識別子と復元」、D-094）。
 *
 * <p>集約を組み立てるだけとし、検証などの業務の判断は行わない。
 *
 * @param <S> 組み立ての元になる値
 * @param <T> 組み立てる集約
 */
public interface Factory<S, T> {

	/**
	 * 組み立ての元になる値から、集約を組み立てる。
	 *
	 * @param source 組み立ての元になる値
	 * @return 組み立てた集約
	 */
	T create(S source);
}
