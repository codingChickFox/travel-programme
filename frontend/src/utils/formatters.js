/**
 * Centralized formatting utilities for the Travel Manager application.
 * 
 * Localization Settings:
 * - Language: English (en)
 * - Number format: Portuguese-Portugal (pt-PT)
 * - Currency: Euro (€)
 * - Date format: DD/MM/YYYY
 * - Time format: HH:mm
 */

/**
 * Format a number using Portuguese-Portugal locale
 * @param {number} value - The number to format
 * @returns {string} Formatted number
 */
export const formatNumber = (value) => {
  return new Intl.NumberFormat('pt-PT').format(value);
};

/**
 * Format currency in Euros using Portuguese-Portugal locale
 * @param {number} amount - The amount to format
 * @returns {string} Formatted currency string
 */
export const formatCurrency = (amount) => {
  return new Intl.NumberFormat('pt-PT', {
    style: 'currency',
    currency: 'EUR'
  }).format(amount);
};

/**
 * Format a date string to DD/MM/YYYY format
 * @param {string|Date} dateValue - The date to format (ISO string or Date object)
 * @returns {string} Formatted date string in DD/MM/YYYY format
 */
export const formatDate = (dateValue) => {
  if (!dateValue) return 'N/A';
  
  try {
    const date = typeof dateValue === 'string' ? new Date(dateValue) : dateValue;
    
    // Check if date is valid
    if (isNaN(date.getTime())) return 'N/A';
    
    const day = String(date.getDate()).padStart(2, '0');
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const year = date.getFullYear();
    
    return `${day}/${month}/${year}`;
  } catch (error) {
    console.error('Error formatting date:', error);
    return 'N/A';
  }
};

/**
 * Format time to HH:mm format
 * @param {string|Date} timeValue - The time to format (ISO string or Date object)
 * @returns {string} Formatted time string in HH:mm format
 */
export const formatTime = (timeValue) => {
  if (!timeValue) return 'N/A';
  
  try {
    const date = typeof timeValue === 'string' ? new Date(timeValue) : timeValue;
    
    // Check if date is valid
    if (isNaN(date.getTime())) return 'N/A';
    
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    
    return `${hours}:${minutes}`;
  } catch (error) {
    console.error('Error formatting time:', error);
    return 'N/A';
  }
};

/**
 * Format a date and time together
 * @param {string|Date} dateTimeValue - The date-time to format
 * @returns {string} Formatted date-time string in DD/MM/YYYY HH:mm format
 */
export const formatDateTime = (dateTimeValue) => {
  if (!dateTimeValue) return 'N/A';
  
  const datePart = formatDate(dateTimeValue);
  const timePart = formatTime(dateTimeValue);
  
  if (datePart === 'N/A' || timePart === 'N/A') return 'N/A';
  
  return `${datePart} ${timePart}`;
};
