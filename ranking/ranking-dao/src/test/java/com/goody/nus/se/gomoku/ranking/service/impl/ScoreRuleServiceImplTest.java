package com.goody.nus.se.gomoku.ranking.service.impl;

import com.goody.nus.se.gomoku.ranking.model.dao.ScoreRuleMapper;
import com.goody.nus.se.gomoku.ranking.model.dto.ScoreRuleDTO;
import com.goody.nus.se.gomoku.ranking.model.entity.ScoreRule;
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
 * Unit test for {@link ScoreRuleServiceImpl}
 *
 * @author Claude
 * @version 1.0
 */
class ScoreRuleServiceImplTest {

    @Mock
    private ScoreRuleMapper scoreRuleMapper;

    @InjectMocks
    private ScoreRuleServiceImpl scoreRuleService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save_withValidDTO_shouldReturnId() {
        // Given
        ScoreRuleDTO dto = ScoreRuleDTO.builder()
                .build();

        when(scoreRuleMapper.insertSelective(any(ScoreRule.class))).thenAnswer(invocation -> {
            ScoreRule entity = invocation.getArgument(0);
            entity.setId(999L);
            return 1;
        });

        // When
        Long result = scoreRuleService.save(dto);

        // Then
        assertNotNull(result);
        verify(scoreRuleMapper, times(1)).insertSelective(any(ScoreRule.class));
    }

    @Test
    void save_withNullDTO_shouldReturnNull() {
        // When
        Long result = scoreRuleService.save(null);

        // Then
        assertNull(result);
        verify(scoreRuleMapper, never()).insertSelective(any());
    }

    @Test
    void update_withValidDTO_shouldReturnOne() {
        // Given
        ScoreRuleDTO dto = ScoreRuleDTO.builder()
                .id(123L)
                .build();

        when(scoreRuleMapper.updateByPrimaryKeySelective(any(ScoreRule.class))).thenReturn(1);

        // When
        int result = scoreRuleService.update(dto);

        // Then
        assertEquals(1, result);
        verify(scoreRuleMapper, times(1)).updateByPrimaryKeySelective(any(ScoreRule.class));
    }

    @Test
    void deleteById_withValidId_shouldReturnOne() {
        // Given
        Long id = 123L;
        when(scoreRuleMapper.deleteByPrimaryKey(id)).thenReturn(1);

        // When
        int result = scoreRuleService.deleteById(id);

        // Then
        assertEquals(1, result);
        verify(scoreRuleMapper, times(1)).deleteByPrimaryKey(id);
    }

    @Test
    void findById_withExistingId_shouldReturnDTO() {
        // Given
        Long id = 123L;
        ScoreRule entity = new ScoreRule();
        entity.setId(id);

        when(scoreRuleMapper.selectByPrimaryKey(id)).thenReturn(Optional.of(entity));

        // When
        ScoreRuleDTO result = scoreRuleService.findById(id);

        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(scoreRuleMapper, times(1)).selectByPrimaryKey(id);
    }

    @Test
    void findById_withNullId_shouldReturnNull() {
        // When
        ScoreRuleDTO result = scoreRuleService.findById(null);

        // Then
        assertNull(result);
        verify(scoreRuleMapper, never()).selectByPrimaryKey(any());
    }
}
