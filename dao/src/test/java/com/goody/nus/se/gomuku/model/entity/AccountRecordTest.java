package com.goody.nus.se.gomuku.model.entity;

import com.goody.nus.se.gomuku.model.DbTestBase;
import com.goody.nus.se.gomuku.model.dao.AccountRecordDynamicSqlSupport;
import com.goody.nus.se.gomuku.model.dao.AccountRecordMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

/**
 * TODO
 *
 * @author Haotian
 * @version 1.0, 2025/9/11
 */
class AccountRecordTest extends DbTestBase {

    @Autowired
    private AccountRecordMapper accountRecordMapper;


    @Test
    public void testDynamicSqlSupport() {
        System.out.println(accountRecordMapper.select(s -> s
                .where(AccountRecordDynamicSqlSupport.id, isEqualTo(1L))
        ));


        accountRecordMapper.insert(new AccountRecord());
    }

}
