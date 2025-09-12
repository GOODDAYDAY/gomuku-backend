package com.goody.nus.se.gomuku.model.dao.custom;

import com.goody.nus.se.gomuku.model.entity.AccountRecord;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Custom mapper for AccountRecord with handwritten SQL using MyBatis annotations
 * This demonstrates various SQL operations using @Select, @Insert, @Update, @Delete
 */
@Mapper
public interface CustomAccountMapper {

    /**
     * Find account records by user ID with custom SQL
     */
    @Select("SELECT * FROM account_record WHERE user_id = #{userId} ORDER BY created DESC")
    List<AccountRecord> findByUserId(Long userId);

    /**
     * Find account records by user ID and type
     */
    @Select("SELECT * FROM account_record WHERE user_id = #{userId} AND type = #{type}")
    List<AccountRecord> findByUserIdAndType(@Param("userId") Long userId, @Param("type") Byte type);

    /**
     * Get account balance for a user (sum of all values)
     */
    @Select("SELECT COALESCE(SUM(value), 0) as balance FROM account_record WHERE user_id = #{userId}")
    Long getAccountBalance(Long userId);

    /**
     * Count records by user ID and date range
     */
    @Select("SELECT COUNT(*) FROM account_record " +
            "WHERE user_id = #{userId} " +
            "AND created BETWEEN #{startDate} AND #{endDate}")
    Long countRecordsByUserAndDateRange(@Param("userId") Long userId,
                                        @Param("startDate") LocalDateTime startDate,
                                        @Param("endDate") LocalDateTime endDate);

    /**
     * Find recent transactions (last N records)
     */
    @Select("SELECT * FROM account_record " +
            "WHERE user_id = #{userId} " +
            "ORDER BY created DESC " +
            "LIMIT #{limit}")
    List<AccountRecord> findRecentTransactions(@Param("userId") Long userId, @Param("limit") int limit);

    /**
     * Find records with value greater than specified amount
     */
    @Select("SELECT * FROM account_record " +
            "WHERE user_id = #{userId} AND ABS(value) > #{minAmount} " +
            "ORDER BY created DESC")
    List<AccountRecord> findLargeTransactions(@Param("userId") Long userId, @Param("minAmount") Long minAmount);

    /**
     * Insert account record with returning generated ID
     */
    @Insert("INSERT INTO account_record " +
            "(user_id, type, biz_type, biz_id, limit_account_id, value, " +
            "original_available, current_available, description, created, updated, tenant_id) " +
            "VALUES (#{userId}, #{type}, #{bizType}, #{bizId}, #{limitAccountId}, #{value}, " +
            "#{originalAvailable}, #{currentAvailable}, #{description}, #{created}, #{updated}, #{tenantId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertRecord(AccountRecord record);

    /**
     * Batch insert multiple records
     */
    @Insert({
            "<script>",
            "INSERT INTO account_record ",
            "(user_id, type, biz_type, biz_id, limit_account_id, value, ",
            "original_available, current_available, description, created, updated, tenant_id) ",
            "VALUES ",
            "<foreach collection='records' item='record' separator=','>",
            "(#{record.userId}, #{record.type}, #{record.bizType}, #{record.bizId}, #{record.limitAccountId}, #{record.value}, ",
            "#{record.originalAvailable}, #{record.currentAvailable}, #{record.description}, #{record.created}, #{record.updated}, #{record.tenantId})",
            "</foreach>",
            "</script>"
    })
    int batchInsertRecords(@Param("records") List<AccountRecord> records);

    /**
     * Update record description by ID
     */
    @Update("UPDATE account_record SET description = #{description}, updated = #{updatedTime} WHERE id = #{id}")
    int updateDescription(@Param("id") Long id,
                          @Param("description") String description,
                          @Param("updatedTime") LocalDateTime updatedTime);

    /**
     * Update multiple records by user ID and type
     */
    @Update("UPDATE account_record SET description = #{newDescription}, updated = #{updatedTime} " +
            "WHERE user_id = #{userId} AND type = #{type}")
    int updateDescriptionByUserIdAndType(@Param("userId") Long userId,
                                         @Param("type") Byte type,
                                         @Param("newDescription") String newDescription,
                                         @Param("updatedTime") LocalDateTime updatedTime);

    /**
     * Delete records older than specified date
     */
    @Delete("DELETE FROM account_record WHERE created < #{cutoffDate}")
    int deleteOldRecords(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Delete records by user ID and business type
     */
    @Delete("DELETE FROM account_record WHERE user_id = #{userId} AND biz_type = #{bizType}")
    int deleteByUserIdAndBizType(@Param("userId") Long userId, @Param("bizType") Byte bizType);

    /**
     * Complex query with multiple conditions using dynamic SQL
     */
    @Select({
            "<script>",
            "SELECT * FROM account_record WHERE 1=1",
            "<if test='userId != null'>",
            "  AND user_id = #{userId}",
            "</if>",
            "<if test='type != null'>",
            "  AND type = #{type}",
            "</if>",
            "<if test='bizType != null'>",
            "  AND biz_type = #{bizType}",
            "</if>",
            "<if test='startDate != null'>",
            "  AND created &gt;= #{startDate}",
            "</if>",
            "<if test='endDate != null'>",
            "  AND created &lt;= #{endDate}",
            "</if>",
            "<if test='minAmount != null'>",
            "  AND ABS(value) &gt;= #{minAmount}",
            "</if>",
            "ORDER BY created DESC",
            "<if test='limit != null'>",
            "  LIMIT #{limit}",
            "</if>",
            "</script>"
    })
    List<AccountRecord> findRecordsWithConditions(@Param("userId") Long userId,
                                                  @Param("type") Byte type,
                                                  @Param("bizType") Byte bizType,
                                                  @Param("startDate") LocalDateTime startDate,
                                                  @Param("endDate") LocalDateTime endDate,
                                                  @Param("minAmount") Long minAmount,
                                                  @Param("limit") Integer limit);

    /**
     * Get user account summary with aggregated data
     */
    @Select("SELECT " +
            "user_id, " +
            "COUNT(*) as transaction_count, " +
            "SUM(CASE WHEN value > 0 THEN value ELSE 0 END) as total_credits, " +
            "SUM(CASE WHEN value < 0 THEN ABS(value) ELSE 0 END) as total_debits, " +
            "SUM(value) as net_balance, " +
            "MAX(created) as last_transaction_date " +
            "FROM account_record " +
            "WHERE user_id = #{userId} " +
            "GROUP BY user_id")
    @Results({
            @Result(column = "user_id", property = "userId"),
            @Result(column = "transaction_count", property = "transactionCount"),
            @Result(column = "total_credits", property = "totalCredits"),
            @Result(column = "total_debits", property = "totalDebits"),
            @Result(column = "net_balance", property = "netBalance"),
            @Result(column = "last_transaction_date", property = "lastTransactionDate")
    })
    AccountSummary getAccountSummary(Long userId);

    /**
     * Find users with transactions in date range
     */
    @Select("SELECT DISTINCT user_id FROM account_record " +
            "WHERE created BETWEEN #{startDate} AND #{endDate}")
    List<Long> findActiveUsersInDateRange(@Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate);

    /**
     * Get transaction statistics by type
     */
    @Select("SELECT " +
            "type, " +
            "COUNT(*) as count, " +
            "SUM(value) as total_value, " +
            "AVG(value) as avg_value " +
            "FROM account_record " +
            "WHERE user_id = #{userId} " +
            "GROUP BY type " +
            "ORDER BY type")
    List<TransactionTypeStats> getTransactionStatsByType(Long userId);

    /**
     * Data Transfer Object for account summary
     */
    class AccountSummary {
        private Long userId;
        private Long transactionCount;
        private Long totalCredits;
        private Long totalDebits;
        private Long netBalance;
        private LocalDateTime lastTransactionDate;

        // Getters and setters
        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Long getTransactionCount() {
            return transactionCount;
        }

        public void setTransactionCount(Long transactionCount) {
            this.transactionCount = transactionCount;
        }

        public Long getTotalCredits() {
            return totalCredits;
        }

        public void setTotalCredits(Long totalCredits) {
            this.totalCredits = totalCredits;
        }

        public Long getTotalDebits() {
            return totalDebits;
        }

        public void setTotalDebits(Long totalDebits) {
            this.totalDebits = totalDebits;
        }

        public Long getNetBalance() {
            return netBalance;
        }

        public void setNetBalance(Long netBalance) {
            this.netBalance = netBalance;
        }

        public LocalDateTime getLastTransactionDate() {
            return lastTransactionDate;
        }

        public void setLastTransactionDate(LocalDateTime lastTransactionDate) {
            this.lastTransactionDate = lastTransactionDate;
        }
    }

    /**
     * Data Transfer Object for transaction type statistics
     */
    class TransactionTypeStats {
        private Byte type;
        private Long count;
        private Long totalValue;
        private Double avgValue;

        // Getters and setters
        public Byte getType() {
            return type;
        }

        public void setType(Byte type) {
            this.type = type;
        }

        public Long getCount() {
            return count;
        }

        public void setCount(Long count) {
            this.count = count;
        }

        public Long getTotalValue() {
            return totalValue;
        }

        public void setTotalValue(Long totalValue) {
            this.totalValue = totalValue;
        }

        public Double getAvgValue() {
            return avgValue;
        }

        public void setAvgValue(Double avgValue) {
            this.avgValue = avgValue;
        }
    }
}
