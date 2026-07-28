package com.example.training;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * 経費精算サービス。
 *
 * 精算ルール:
 * - 交通費(TRANSPORT)は 1明細あたり上限 3,000 円。超えた分は支給しない
 * - 食事代(MEAL)は半額支給（1円未満は切り捨て）
 * - 宿泊費(LODGING)は 1明細あたり上限 10,000 円。超えた分は支給しない
 * - その他(OTHER)は全額支給
 * - amount は 1 以上でなければならない
 * - 合計支給額が 50,000 円を超える場合は申請できない
 */
@Service
public class ExpenseService {

    static final int TRANSPORT_CAP = 3_000;
    static final int LODGING_CAP = 10_000;
    static final int TOTAL_CAP = 50_000;

    /** 1明細の支給額を計算する。amount が 0 以下の場合は {@link IllegalArgumentException} をスローする。 */
    public int reimburse(ExpenseItem item) {
        if (item.amount() <= 0) {
            throw new IllegalArgumentException("amount must be positive: " + item.amount());
        }
        return switch (item.category()) {
            case TRANSPORT -> Math.min(item.amount(), TRANSPORT_CAP);
            case MEAL -> item.amount() / 2;
            case LODGING -> Math.min(item.amount(), LODGING_CAP);
            case OTHER -> item.amount();
        };
    }

    /**
     * 全明細の支給額合計を計算する。
     * 合計が {@value #TOTAL_CAP} 円を超える場合は {@link IllegalStateException} をスローする。
     */
    public int total(List<ExpenseItem> items) {
        int sum = items.stream().mapToInt(this::reimburse).sum();
        if (sum > TOTAL_CAP) {
            throw new IllegalStateException("合計支給額が上限を超えています: " + sum + " 円（上限 " + TOTAL_CAP + " 円）");
        }
        return sum;
    }

    /** 費目ごとの支給額内訳を返す。明細がない費目はマップに含まれない。 */
    public Map<ExpenseItem.Category, Integer> breakdown(List<ExpenseItem> items) {
        return items.stream().collect(
                Collectors.groupingBy(
                        ExpenseItem::category,
                        Collectors.summingInt(this::reimburse)));
    }
}