package com.goody.nus.se.gomoku.ranking.service.impl;

import com.goody.nus.se.gomoku.ranking.model.dao.RankingMapper;
import com.goody.nus.se.gomoku.ranking.model.dao.customer.CustomerRankingMapper;
import com.goody.nus.se.gomoku.ranking.model.dto.RankingDTO;
import com.goody.nus.se.gomoku.ranking.model.entity.Ranking;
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
 * Unit test for {@link RankingServiceImpl}
 *
 * @author Claude
 * @version 1.0
 */
class RankingServiceImplTest {

    @Mock
    private RankingMapper rankingMapper;

    @Mock
    private CustomerRankingMapper customerRankingMapper;

    @InjectMocks
    private RankingServiceImpl rankingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save_withValidDTO_shouldReturnId() {
        // Given
        RankingDTO dto = RankingDTO.builder()
                .userId(123L)
                .build();

        when(rankingMapper.insertSelective(any(Ranking.class))).thenAnswer(invocation -> {
            Ranking entity = invocation.getArgument(0);
            entity.setId(999L);
            return 1;
        });

        // When
        Long result = rankingService.save(dto);

        // Then
        assertNotNull(result);
        verify(rankingMapper, times(1)).insertSelective(any(Ranking.class));
    }

    @Test
    void save_withNullDTO_shouldReturnNull() {
        // When
        Long result = rankingService.save(null);

        // Then
        assertNull(result);
        verify(rankingMapper, never()).insertSelective(any());
    }

    @Test
    void update_withValidDTO_shouldReturnOne() {
        // Given
        RankingDTO dto = RankingDTO.builder()
                .id(123L)
                .userId(456L)
                .build();

        when(rankingMapper.updateByPrimaryKeySelective(any(Ranking.class))).thenReturn(1);

        // When
        int result = rankingService.update(dto);

        // Then
        assertEquals(1, result);
        verify(rankingMapper, times(1)).updateByPrimaryKeySelective(any(Ranking.class));
    }

    @Test
    void deleteById_withValidId_shouldReturnOne() {
        // Given
        Long id = 123L;
        when(rankingMapper.deleteByPrimaryKey(id)).thenReturn(1);

        // When
        int result = rankingService.deleteById(id);

        // Then
        assertEquals(1, result);
        verify(rankingMapper, times(1)).deleteByPrimaryKey(id);
    }

    @Test
    void findById_withExistingId_shouldReturnDTO() {
        // Given
        Long id = 123L;
        Ranking entity = new Ranking();
        entity.setId(id);
        entity.setUserId(456L);

        when(rankingMapper.selectByPrimaryKey(id)).thenReturn(Optional.of(entity));

        // When
        RankingDTO result = rankingService.findById(id);

        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals(456L, result.getUserId());
        verify(rankingMapper, times(1)).selectByPrimaryKey(id);
    }

    @Test
    void findById_withNullId_shouldReturnNull() {
        // When
        RankingDTO result = rankingService.findById(null);

        // Then
        assertNull(result);
        verify(rankingMapper, never()).selectByPrimaryKey(any());
    }
}
