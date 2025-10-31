package com.goody.nus.se.gomoku.ranking.service.impl;

import com.goody.nus.se.gomoku.ranking.model.dao.LevelRuleMapper;
import com.goody.nus.se.gomoku.ranking.model.dto.LevelRuleDTO;
import com.goody.nus.se.gomoku.ranking.model.entity.LevelRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link LevelRuleServiceImpl}
 *
 * @author Claude
 * @version 1.0
 */
class LevelRuleServiceImplTest {

    @Mock
    private LevelRuleMapper levelRuleMapper;

    @InjectMocks
    private LevelRuleServiceImpl levelRuleService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save_withValidDTO_shouldReturnId() {
        // Given
        LevelRuleDTO dto = LevelRuleDTO.builder()
                .build();

        when(levelRuleMapper.insertSelective(any(LevelRule.class))).thenAnswer(invocation -> {
            LevelRule entity = invocation.getArgument(0);
            entity.setId(999L);
            return 1;
        });

        // When
        Long result = levelRuleService.save(dto);

        // Then
        assertNotNull(result);
        verify(levelRuleMapper, times(1)).insertSelective(any(LevelRule.class));
    }

    @Test
    void save_withNullDTO_shouldReturnNull() {
        // When
        Long result = levelRuleService.save(null);

        // Then
        assertNull(result);
        verify(levelRuleMapper, never()).insertSelective(any());
    }

    @Test
    void update_withValidDTO_shouldReturnOne() {
        // Given
        LevelRuleDTO dto = LevelRuleDTO.builder()
                .id(123L)
                .build();

        when(levelRuleMapper.updateByPrimaryKeySelective(any(LevelRule.class))).thenReturn(1);

        // When
        int result = levelRuleService.update(dto);

        // Then
        assertEquals(1, result);
        verify(levelRuleMapper, times(1)).updateByPrimaryKeySelective(any(LevelRule.class));
    }

    @Test
    void deleteById_withValidId_shouldReturnOne() {
        // Given
        Long id = 123L;
        when(levelRuleMapper.deleteByPrimaryKey(id)).thenReturn(1);

        // When
        int result = levelRuleService.deleteById(id);

        // Then
        assertEquals(1, result);
        verify(levelRuleMapper, times(1)).deleteByPrimaryKey(id);
    }

    @Test
    void findById_withExistingId_shouldReturnDTO() {
        // Given
        Long id = 123L;
        LevelRule entity = new LevelRule();
        entity.setId(id);

        when(levelRuleMapper.selectByPrimaryKey(id)).thenReturn(Optional.of(entity));

        // When
        LevelRuleDTO result = levelRuleService.findById(id);

        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(levelRuleMapper, times(1)).selectByPrimaryKey(id);
    }

    @Test
    void findById_withNullId_shouldReturnNull() {
        // When
        LevelRuleDTO result = levelRuleService.findById(null);

        // Then
        assertNull(result);
        verify(levelRuleMapper, never()).selectByPrimaryKey(any());
    }
}
