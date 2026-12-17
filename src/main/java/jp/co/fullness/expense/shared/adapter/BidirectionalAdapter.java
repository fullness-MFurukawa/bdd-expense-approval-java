package jp.co.fullness.expense.shared.adapter;

/**
 * 変換元と変換先を相互に変換する（architecture.md「層に属さない共通のパッケージ（shared）」、D-093）。
 *
 * <p>{@link Adapter} の変換に、変換先から変換元を復元する処理を加える。
 *
 * @param <S> 変換元
 * @param <T> 変換先
 */
public interface BidirectionalAdapter<S, T> extends Adapter<S, T> {

	/**
	 * 変換先から変換元を復元する。
	 *
	 * @param target 変換先
	 * @return 復元した変換元
	 */
	S restore(T target);
}
