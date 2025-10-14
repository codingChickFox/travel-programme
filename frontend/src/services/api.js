import axios from 'axios';

// Get API URL from runtime config (set at container startup) or fallback to localhost
const API_BASE_URL = window._env_?.REACT_APP_API_URL || 'http://localhost:8081/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Travel Groups
export const getTravelGroups = () => api.get('/travel-groups');
export const getTravelGroup = (id) => api.get(`/travel-groups/${id}`);
export const createTravelGroup = (data) => api.post('/travel-groups', data);
export const updateTravelGroup = (id, data) => api.put(`/travel-groups/${id}`, data);
export const deleteTravelGroup = (id) => api.delete(`/travel-groups/${id}`);
export const addTravelerToGroup = (groupId, travelerId) => api.post(`/travel-groups/${groupId}/travelers/${travelerId}`);
export const removeTravelerFromGroup = (groupId, travelerId) => api.delete(`/travel-groups/${groupId}/travelers/${travelerId}`);

// Travels
export const getTravels = (groupId) => api.get('/travels', { params: { groupId } });
export const getTravel = (id) => api.get(`/travels/${id}`);
export const getTravelDetail = (id) => api.get(`/travels/${id}/detail`);
export const createTravel = (data) => api.post('/travels', data);
export const updateTravel = (id, data) => api.put(`/travels/${id}`, data);
export const deleteTravel = (id) => api.delete(`/travels/${id}`);

// Travelers
export const getTravelers = (travelId) => api.get('/travelers', { params: { travelId } });
export const getTraveler = (id) => api.get(`/travelers/${id}`);
export const createTraveler = (data) => api.post('/travelers', data);
export const updateTraveler = (id, data) => api.put(`/travelers/${id}`, data);
export const deleteTraveler = (id) => api.delete(`/travelers/${id}`);

// Expenses
export const getExpenses = (travelId) => api.get('/expenses', { params: { travelId } });
export const getExpense = (id) => api.get(`/expenses/${id}`);
export const createExpense = (data) => api.post('/expenses', data);
export const updateExpense = (id, data) => api.put(`/expenses/${id}`, data);
export const deleteExpense = (id) => api.delete(`/expenses/${id}`);

// Expense Splits
export const getExpenseSplits = (expenseId) => api.get(`/expenses/${expenseId}/splits`);
export const getTravelerExpenseSplits = (travelerId) => api.get(`/expenses/splits/traveler/${travelerId}`);
export const createExpenseSplit = (data) => api.post('/expenses/splits', data);

// Flight Costs
export const createFlightCost = (data) => api.post('/expenses/flight-costs', data);
export const updateFlightCostSplits = (expenseId, data) => api.put(`/expenses/flight-costs/${expenseId}/splits`, data);
export const getFlightCost = (expenseId) => api.get(`/expenses/flight-costs/${expenseId}`);

export default api;
