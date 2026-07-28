package com.example.training;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.training.ExpenseItem.Category;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ExpenseServiceTest {

    private final ExpenseService service = new ExpenseService();

    @Test
    @DisplayName("交通費: 上限以内なら全額支給される")
    void transportWithinCap() {
        assertThat(service.reimburse(new ExpenseItem(Category.TRANSPORT, 1_200))).isEqualTo(1_200);
    }

    @Test
    @DisplayName("交通費: 上限を超えた分は支給されない（上限3,000円で頭打ち）")
    void transportOverCap() {
        assertThat(service.reimburse(new ExpenseItem(Category.TRANSPORT, 5_000))).isEqualTo(3_000);
    }

    @Test
    @DisplayName("交通費: ちょうど上限額なら全額支給される")
    void transportExactlyCap() {
        assertThat(service.reimburse(new ExpenseItem(Category.TRANSPORT, 3_000))).isEqualTo(3_000);
    }

    @Test
    @DisplayName("食事代: 半額支給・1円未満は切り捨て")
    void mealHalfRoundedDown() {
        assertThat(service.reimburse(new ExpenseItem(Category.MEAL, 1_001))).isEqualTo(500);
    }

    @Test
    @DisplayName("食事代: 偶数額はちょうど半額")
    void mealHalfEven() {
        assertThat(service.reimburse(new ExpenseItem(Category.MEAL, 1_000))).isEqualTo(500);
    }

    @Test
    @DisplayName("その他: 全額支給される")
    void otherFullAmount() {
        assertThat(service.reimburse(new ExpenseItem(Category.OTHER, 8_000))).isEqualTo(8_000);
    }

    @Test
    @DisplayName("宿泊費: 上限以内なら全額支給される")
    void lodgingWithinCap() {
        assertThat(service.reimburse(new ExpenseItem(Category.LODGING, 8_000))).isEqualTo(8_000);
    }

    @Test
    @DisplayName("宿泊費: 上限を超えた分は支給されない（上限10,000円で頭打ち）")
    void lodgingOverCap() {
        assertThat(service.reimburse(new ExpenseItem(Category.LODGING, 15_000))).isEqualTo(10_000);
    }

    @Test
    @DisplayName("宿泊費: ちょうど上限額なら全額支給される")
    void lodgingExactlyCap() {
        assertThat(service.reimburse(new ExpenseItem(Category.LODGING, 10_000))).isEqualTo(10_000);
    }

    @Test
    @DisplayName("合計: 全明細の支給額が合算される")
    void totalSumsReimbursedAmounts() {
        var items = List.of(
                new ExpenseItem(Category.TRANSPORT, 5_000), // -> 3,000
                new ExpenseItem(Category.MEAL, 1_000),      // -> 500
                new ExpenseItem(Category.OTHER, 2_000));    // -> 2,000
        assertThat(service.total(items)).isEqualTo(5_500);
    }

    @Test
    @DisplayName("合計: 明細が空なら0円")
    void totalEmpty() {
        assertThat(service.total(List.of())).isZero();
    }

    // --- バリデーション ---

    @Test
    @DisplayName("バリデーション: amount が0のとき例外をスローする")
    void reimburseZeroAmountThrows() {
        assertThatThrownBy(() -> service.reimburse(new ExpenseItem(Category.OTHER, 0)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("バリデーション: amount が負のとき例外をスローする")
    void reimburseNegativeAmountThrows() {
        assertThatThrownBy(() -> service.reimburse(new ExpenseItem(Category.TRANSPORT, -1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // --- 申請上限チェック ---

    @Test
    @DisplayName("申請上限: 合計支給額がちょうど50,000円なら成功する")
    void totalExactlyCapSucceeds() {
        var items = List.of(new ExpenseItem(Category.OTHER, 50_000));
        assertThat(service.total(items)).isEqualTo(50_000);
    }

    @Test
    @DisplayName("申請上限: 合計支給額が50,000円を超えると例外をスローする")
    void totalOverCapThrows() {
        var items = List.of(new ExpenseItem(Category.OTHER, 50_001));
        assertThatThrownBy(() -> service.total(items))
                .isInstanceOf(IllegalStateException.class);
    }

    // --- 費目別集計 ---

    @Test
    @DisplayName("費目別集計: 各費目の支給額が正しく集計される")
    void breakdownByCategory() {
        var items = List.of(
                new ExpenseItem(Category.TRANSPORT, 5_000), // -> 3,000
                new ExpenseItem(Category.MEAL, 1_000),      // -> 500
                new ExpenseItem(Category.OTHER, 2_000));    // -> 2,000
        Map<Category, Integer> result = service.breakdown(items);
        assertThat(result).containsEntry(Category.TRANSPORT, 3_000)
                          .containsEntry(Category.MEAL, 500)
                          .containsEntry(Category.OTHER, 2_000);
    }

    @Test
    @DisplayName("費目別集計: 同じ費目が複数あれば合算される")
    void breakdownSumsSameCategory() {
        var items = List.of(
                new ExpenseItem(Category.MEAL, 1_000), // -> 500
                new ExpenseItem(Category.MEAL, 2_000)  // -> 1,000
        );
        assertThat(service.breakdown(items)).containsEntry(Category.MEAL, 1_500);
    }

    @Test
    @DisplayName("費目別集計: 明細が空ならマップも空")
    void breakdownEmpty() {
        assertThat(service.breakdown(List.of())).isEmpty();
    }
}
