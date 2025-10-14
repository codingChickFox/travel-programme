/**
 * Unit tests for formatter utilities
 */

import { formatCurrency, formatDate, formatTime, formatDateTime, formatNumber } from './formatters';

describe('Formatters', () => {
  describe('formatCurrency', () => {
    it('should format currency in Euros with pt-PT locale', () => {
      // Intl.NumberFormat uses non-breaking space (U+00A0) before the euro symbol
      expect(formatCurrency(100.50)).toMatch(/100,50\u00A0€/);
      expect(formatCurrency(1234.56)).toMatch(/1234,56\u00A0€/);
    });

    it('should handle large numbers', () => {
      const result = formatCurrency(10000);
      expect(result).toContain('€');
      expect(result).toContain('10');
    });
  });

  describe('formatNumber', () => {
    it('should format numbers with pt-PT locale', () => {
      const result = formatNumber(1234.56);
      expect(result).toContain('1234');
    });
  });

  describe('formatDate', () => {
    it('should format dates as DD/MM/YYYY', () => {
      expect(formatDate('2024-03-15')).toBe('15/03/2024');
      expect(formatDate('2024-12-31')).toBe('31/12/2024');
      expect(formatDate('2024-01-01')).toBe('01/01/2024');
    });

    it('should handle null and undefined', () => {
      expect(formatDate(null)).toBe('N/A');
      expect(formatDate(undefined)).toBe('N/A');
      expect(formatDate('')).toBe('N/A');
    });

    it('should handle Date objects', () => {
      const date = new Date('2024-03-15');
      const result = formatDate(date);
      expect(result).toContain('/03/2024');
    });
  });

  describe('formatTime', () => {
    it('should format time as HH:mm', () => {
      const date1 = new Date('2024-03-15T14:30:00');
      const date2 = new Date('2024-03-15T09:05:00');
      const date3 = new Date('2024-03-15T23:59:00');
      
      expect(formatTime(date1)).toBe('14:30');
      expect(formatTime(date2)).toBe('09:05');
      expect(formatTime(date3)).toBe('23:59');
    });

    it('should handle null and undefined', () => {
      expect(formatTime(null)).toBe('N/A');
      expect(formatTime(undefined)).toBe('N/A');
      expect(formatTime('')).toBe('N/A');
    });
  });

  describe('formatDateTime', () => {
    it('should format date and time together', () => {
      const dateTime = new Date('2024-03-15T14:30:00');
      const result = formatDateTime(dateTime);
      expect(result).toContain('/03/2024');
      expect(result).toContain('14:30');
    });

    it('should handle null and undefined', () => {
      expect(formatDateTime(null)).toBe('N/A');
      expect(formatDateTime(undefined)).toBe('N/A');
    });
  });
});
