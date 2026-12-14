package com.example.backoffice.customer.dto;

import lombok.Getter;
import java.util.List;

@Getter
public class CustomerGetListResponseDto {

    private final List<CustomerGetResponseDto> customers;
    private final Pagination pagination;

    public CustomerGetListResponseDto(List<CustomerGetResponseDto> customers, Pagination pagination)
    {
        this.customers = customers;
        this.pagination = pagination;
    }

    @Getter
    public static class Pagination {

        private final int currentPage;
        private final int pageSize;
        private final long totalElements;
        private final int totalPages;

        public Pagination(int currentPage, int pageSize, long totalElements, int totalPages)
        {
            this.currentPage = currentPage;
            this.pageSize = pageSize;
            this.totalElements = totalElements;
            this.totalPages = totalPages;
        }

    }
}