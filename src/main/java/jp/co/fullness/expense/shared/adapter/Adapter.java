package jp.co.fullness.expense.shared.adapter;

/**
 * 変換元を変換先に変換する（architecture.md「層に属さない共通のパッケージ（shared）」、D-093）。
 *
 * <p>各層の adapter パッケージのクラスが実装する。
 *
 * @param <S> 変換元
 * @param <T> 変換先
 */
public interface Adapter<S, T> {

	/**
	 * 変換元を変換先に変換する。
	 *
	 * @param source 変換元
	 * @return 変換先
	 */
	T convert(S source);
}
