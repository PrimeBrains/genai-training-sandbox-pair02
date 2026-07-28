package com.example.training;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 経費精算サービス。
 *
 * 精算ルール:
 * - 交通費(TRANSPORT)は 1明細あたり上限 3,000 円。超えた分は支給しない
 * - 食事代(MEAL)は半額支給（1円未満は切り捨て）
 * - 宿泊費(LODGING)は 1明細あたり上限 10,000 円。超えた分は支給しない
 * - その他(OTHER)は全額支給
 *
 * バリデーション:
 * - amount が 0 以下の場合は {@link IllegalArgumentException} をスローする
 */
@Service
public class ExpenseService {

    private static final Logger log = LoggerFactory.getLogger(ExpenseService.class);

    static final int TRANSPORT_CAP = 3_000;
    static final int LODGING_CAP = 10_000;

    private final AppMessageSource messageSource;

    public ExpenseService(AppMessageSource messageSource) {
        this.messageSource = messageSource;
    }

    /**
     * 1明細の支給額を計算する。
     *
     * @param item 経費明細
     * @return 支給額
     * @throws IllegalArgumentException amount が 0 以下の場合
     */
    public int reimburse(ExpenseItem item) {
        if (item.amount() <= 0) {
            String msg = messageSource.getMessage("error.invalid_input", java.util.Locale.JAPANESE);
            log.error("支給額計算エラー: {} (amount={})", msg, item.amount());
            throw new IllegalArgumentException(msg);
        }
        int result = switch (item.category()) {
            case TRANSPORT -> Math.min(item.amount(), TRANSPORT_CAP);
            case MEAL -> item.amount() / 2;
            case LODGING -> Math.min(item.amount(), LODGING_CAP);
            case OTHER -> item.amount();
        };
        log.info("支給額計算: category={}, amount={}, reimbursed={}", item.category(), item.amount(), result);
        return result;
    }

    /** 全明細の支給額合計を計算する。 */
    public int total(List<ExpenseItem> items) {
        return items.stream().mapToInt(this::reimburse).sum();
    }
}