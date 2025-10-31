package com.goody.nus.se.gomoku.ranking.service.impl;

import com.goody.nus.se.gomoku.ranking.model.dao.LeaderboardRuleMapper;
import com.goody.nus.se.gomoku.ranking.model.dto.LeaderboardRuleDTO;
import com.goody.nus.se.gomoku.ranking.model.entity.LeaderboardRule;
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
 * Unit test for {@link LeaderboardRuleServiceImpl}
 *
 * @author Claude
 * @version 1.0
 */
class LeaderboardRuleServiceImplTest {

    @Mock
    private LeaderboardRuleMapper leaderboardRuleMapper;

    @InjectMocks
    private LeaderboardRuleServiceImpl leaderboardRuleService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save_withValidDTO_shouldReturnId() {
        // Given
        LeaderboardRuleDTO dto = LeaderboardRuleDTO.builder()
                .build();

        when(leaderboardRuleMapper.insertSelective(any(LeaderboardRule.class))).thenAnswer(invocation -> {
            LeaderboardRule entity = invocation.getArgument(0);
            entity.setId(999L);
            return 1;
        });

        // When
        Long result = leaderboardRuleService.save(dto);

        // Then
        assertNotNull(result);
        verify(leaderboardRuleMapper, times(1)).insertSelective(any(LeaderboardRule.class));
    }

    @Test
    void save_withNullDTO_shouldReturnNull() {
        // When
        Long result = leaderboardRuleService.save(null);

        // Then
        assertNull(result);
        verify(leaderboardRuleMapper, never()).insertSelective(any());
    }

    @Test
    void update_withValidDTO_shouldReturnOne() {
        // Given
        LeaderboardRuleDTO dto = LeaderboardRuleDTO.builder()
                .id(123L)
                .build();

        when(leaderboardRuleMapper.updateByPrimaryKeySelective(any(LeaderboardRule.class))).thenReturn(1);

        // When
        int result = leaderboardRuleService.update(dto);

        // Then
        assertEquals(1, result);
        verify(leaderboardRuleMapper, times(1)).updateByPrimaryKeySelective(any(LeaderboardRule.class));
    }

    @Test
    void deleteById_withValidId_shouldReturnOne() {
        // Given
        Long id = 123L;
        when(leaderboardRuleMapper.deleteByPrimaryKey(id)).thenReturn(1);

        // When
        int result = leaderboardRuleService.deleteById(id);

        // Then
        assertEquals(1, result);
        verify(leaderboardRuleMapper, times(1)).deleteByPrimaryKey(id);
    }

    @Test
    void findById_withExistingId_shouldReturnDTO() {
        // Given
        Long id = 123L;
        LeaderboardRule entity = new LeaderboardRule();
        entity.setId(id);

        when(leaderboardRuleMapper.selectByPrimaryKey(id)).thenReturn(Optional.of(entity));

        // When
        LeaderboardRuleDTO result = leaderboardRuleService.findById(id);

        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(leaderboardRuleMapper, times(1)).selectByPrimaryKey(id);
    }

    @Test
    void findById_withNullId_shouldReturnNull() {
        // When
        LeaderboardRuleDTO result = leaderboardRuleService.findById(null);

        // Then
        assertNull(result);
        verify(leaderboardRuleMapper, never()).selectByPrimaryKey(any());
    }
}
