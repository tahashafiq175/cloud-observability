package com.HotelService.impl;

import com.HotelService.entities.Hotel;
import com.HotelService.exceptions.ResourceNotFoundException;
import com.HotelService.repository.HotelRepository;
import com.HotelService.services.HotelService;

import io.opentelemetry.api.baggage.Baggage;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class HotelServiceImpl implements HotelService {

    @Autowired
    private HotelRepository hotelRepository;

    @Override
    public Hotel create(Hotel hotel) {
        String hotelId = UUID.randomUUID().toString();
        hotel.setHotelId(hotelId);
        return hotelRepository.save(hotel);
    }

    @Override
    public List<Hotel> getAll() {
        return hotelRepository.findAll();
    }

    @Override
    public Hotel getById(String id) {
        Span currentSpan = Span.current();
        SpanContext spanContext = currentSpan.getSpanContext();
        boolean valid = spanContext.isValid();
        boolean sampled = valid && spanContext.isSampled();
        String traceId = valid ? spanContext.getTraceId() : "NO-TRACE";
        String spanId = valid ? spanContext.getSpanId() : "NO-SPAN";
        String traceFlags = valid ? String.format("0x%02x", spanContext.getTraceFlags().asByte()) : "NO-FLAGS";
        String userId = Baggage.current().getEntryValue("userId");
        log.info("""

                ============================================================
                🔥 HOTEL SERVICE — CONTEXT + SAMPLING
                Thread         : {}
                Trace ID       : {}
                Span ID        : {}
                Valid          : {}
                Sampled        : {}
                Trace Flags    : {}
                Baggage userId : {}
                ============================================================
                """,
                Thread.currentThread().getName(), traceId, spanId, valid, sampled, traceFlags, userId);
        return hotelRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Resource with desired id does not exists"));}}
