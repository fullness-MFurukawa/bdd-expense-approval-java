package jp.co.fullness.expense.domain.model;

import java.util.List;

/**
 * 承認ルート。承認者の役割を、承認の順序で保持する。
 *
 * @param roles 承認者の役割（承認の順序）
 */
public record ApprovalRoute(List<ApproverRole> roles) {
}
