package com.vsms.service;

import com.vsms.entity.InventoryTransaction;
import com.vsms.entity.JobCard;
import com.vsms.entity.SparePart;
import com.vsms.exception.InsufficientStockException;
import com.vsms.repository.InventoryTransactionRepository;
import com.vsms.repository.SparePartRepository;
import com.vsms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SparePartServiceTest {

    @Mock
    private SparePartRepository sparePartRepository;
    @Mock
    private InventoryTransactionRepository transactionRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SparePartService sparePartService;

    @Test
    void deductForJobCard_UpdatesStockAndLogsTransaction() {
        SparePart part = new SparePart();
        part.setId(1L);
        part.setPartCode("OIL-5W30");
        part.setName("Engine Oil 5W-30");
        part.setStockQuantity(10);

        JobCard jc = new JobCard();
        jc.setId(5L);
        jc.setJobCardNumber("JC-261219-0001");

        sparePartService.deductForJobCard(part, jc, 3);

        assertEquals(7, part.getStockQuantity());
        verify(sparePartRepository).save(part);
        verify(transactionRepository).save(any(InventoryTransaction.class));
    }

    @Test
    void deductForJobCard_InsufficientStock_ThrowsException() {
        SparePart part = new SparePart();
        part.setPartCode("BRK-01");
        part.setName("Brake Pad");
        part.setStockQuantity(2);

        JobCard jc = new JobCard();
        jc.setJobCardNumber("JC-261219-0002");

        assertThrows(InsufficientStockException.class,
                () -> sparePartService.deductForJobCard(part, jc, 5));
        verify(sparePartRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void returnFromJobCard_RestoresStock() {
        SparePart part = new SparePart();
        part.setPartCode("FLT-01");
        part.setName("Air Filter");
        part.setStockQuantity(4);

        JobCard jc = new JobCard();
        jc.setJobCardNumber("JC-261219-0003");

        sparePartService.returnFromJobCard(part, jc, 2);

        assertEquals(6, part.getStockQuantity());
        verify(sparePartRepository).save(part);
        verify(transactionRepository).save(any(InventoryTransaction.class));
    }
}
