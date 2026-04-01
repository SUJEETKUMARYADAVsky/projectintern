package com.finance.backend.service;

import com.finance.backend.dto.record.FinancialRecordCreateRequest;
import com.finance.backend.dto.record.FinancialRecordResponse;
import com.finance.backend.dto.record.FinancialRecordUpdateRequest;
import com.finance.backend.dto.record.PagedResponse;
import com.finance.backend.entity.FinancialRecord;
import com.finance.backend.entity.RecordType;
import com.finance.backend.entity.User;
import com.finance.backend.exception.ResourceNotFoundException;
import com.finance.backend.repository.FinancialRecordRepository;
import com.finance.backend.util.MapperUtil;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class FinancialRecordService {

    private final FinancialRecordRepository financialRecordRepository;
    private final UserService userService;

    @Transactional
    @SuppressWarnings("null")
    public FinancialRecordResponse createRecord(FinancialRecordCreateRequest request) {
        User user = userService.findUserOrThrow(request.getUserId());

        FinancialRecord record = FinancialRecord.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory())
                .date(request.getDate())
                .description(request.getDescription())
                .user(user)
                .build();

        FinancialRecord savedRecord = Objects.requireNonNull(financialRecordRepository.save(record));
        return MapperUtil.toFinancialRecordResponse(savedRecord);
    }

    @Transactional(readOnly = true)
    public PagedResponse<FinancialRecordResponse> getRecords(
            LocalDate startDate,
            LocalDate endDate,
            String category,
            RecordType type,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Specification<FinancialRecord> spec = buildSpecification(startDate, endDate, category, type);
        Page<FinancialRecord> recordPage = financialRecordRepository.findAll(spec, pageable);

        return PagedResponse.<FinancialRecordResponse>builder()
                .content(recordPage.getContent().stream().map(MapperUtil::toFinancialRecordResponse).toList())
                .page(recordPage.getNumber())
                .size(recordPage.getSize())
                .totalElements(recordPage.getTotalElements())
                .totalPages(recordPage.getTotalPages())
                .last(recordPage.isLast())
                .build();
    }

    @Transactional
    public FinancialRecordResponse updateRecord(Long id, FinancialRecordUpdateRequest request) {
        FinancialRecord record = financialRecordRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Financial record not found with id: " + id));

        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory());
        record.setDate(request.getDate());
        record.setDescription(request.getDescription());

        return MapperUtil.toFinancialRecordResponse(financialRecordRepository.save(record));
    }

    @Transactional
    public void deleteRecord(Long id) {
        FinancialRecord record = financialRecordRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Financial record not found with id: " + id));
        financialRecordRepository.delete(Objects.requireNonNull(record));
    }

    @Transactional(readOnly = true)
    public List<FinancialRecordResponse> getRecentRecords() {
        return financialRecordRepository.findTop5ByOrderByDateDescIdDesc().stream()
                .map(MapperUtil::toFinancialRecordResponse)
                .toList();
    }

    private Specification<FinancialRecord> buildSpecification(
            LocalDate startDate,
            LocalDate endDate,
            String category,
            RecordType type
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("date"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("date"), endDate));
            }
            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("category")), category.toLowerCase()));
            }
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
