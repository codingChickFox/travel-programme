import React, { useState, useEffect } from 'react';
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Button,
  Box,
  Typography,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  IconButton,
  Chip,
  Alert,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Checkbox,
  FormControlLabel,
} from '@mui/material';
import EditIcon from '@mui/icons-material/Edit';
import CheckIcon from '@mui/icons-material/Check';
import { createFlightCost, updateFlightCostSplits } from '../services/api';
import { formatCurrency } from '../utils/formatters';

function FlightCostModal({ open, onClose, travelId, travelGroups, travelers, onSuccess }) {
  const [formData, setFormData] = useState({
    bookingReference: '',
    flightCompany: '',
    totalAmount: '',
    expenseDate: '',
    travelGroupId: '',
    individualTravelerIds: [],
  });
  const [splits, setSplits] = useState([]);
  const [error, setError] = useState(null);
  const [editingTravelerId, setEditingTravelerId] = useState(null);
  const [editAmount, setEditAmount] = useState('');

  useEffect(() => {
    if (open) {
      // Reset form when modal opens
      setFormData({
        bookingReference: '',
        flightCompany: '',
        totalAmount: '',
        expenseDate: new Date().toISOString().split('T')[0],
        travelGroupId: '',
        individualTravelerIds: [],
      });
      setSplits([]);
      setError(null);
    }
  }, [open]);

  useEffect(() => {
    // Recalculate splits when travelers or total amount changes
    if (formData.totalAmount && (formData.travelGroupId || formData.individualTravelerIds.length > 0)) {
      calculateInitialSplits();
    }
  }, [formData.travelGroupId, formData.individualTravelerIds, formData.totalAmount]);

  const calculateInitialSplits = () => {
    let travelerList = [];

    // Get travelers from selected group
    if (formData.travelGroupId) {
      const group = travelGroups.find(g => g.id === formData.travelGroupId);
      if (group && group.travelerIds) {
        travelerList = group.travelerIds.map(id => travelers.find(t => t.id === id)).filter(t => t);
      }
    }

    // Add individual travelers
    formData.individualTravelerIds.forEach(id => {
      if (!travelerList.find(t => t.id === id)) {
        const traveler = travelers.find(t => t.id === id);
        if (traveler) {
          travelerList.push(traveler);
        }
      }
    });

    if (travelerList.length === 0) {
      setSplits([]);
      return;
    }

    const totalAmount = parseFloat(formData.totalAmount);
    const splitAmount = (totalAmount / travelerList.length).toFixed(2);
    const remainder = (totalAmount - (splitAmount * travelerList.length)).toFixed(2);

    const newSplits = travelerList.map((traveler, index) => ({
      travelerId: traveler.id,
      travelerName: `${traveler.firstName} ${traveler.lastName}`,
      amount: index === 0 ? (parseFloat(splitAmount) + parseFloat(remainder)).toFixed(2) : splitAmount,
      manualOverride: false,
    }));

    setSplits(newSplits);
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleIndividualTravelersChange = (e) => {
    setFormData(prev => ({ ...prev, individualTravelerIds: e.target.value }));
  };

  const handleStartEdit = (travelerId, currentAmount) => {
    setEditingTravelerId(travelerId);
    setEditAmount(currentAmount);
  };

  const handleSaveEdit = (travelerId) => {
    const newAmount = parseFloat(editAmount);
    if (isNaN(newAmount) || newAmount < 0) {
      setError('Please enter a valid amount');
      return;
    }

    // Update the split with manual override
    const updatedSplits = splits.map(split => 
      split.travelerId === travelerId
        ? { ...split, amount: newAmount.toFixed(2), manualOverride: true }
        : split
    );

    // Recalculate non-overridden splits
    const totalAmount = parseFloat(formData.totalAmount);
    const manualOverrideTotal = updatedSplits
      .filter(s => s.manualOverride)
      .reduce((sum, s) => sum + parseFloat(s.amount), 0);
    
    const autoAdjustSplits = updatedSplits.filter(s => !s.manualOverride);
    
    if (autoAdjustSplits.length > 0) {
      const remainingAmount = totalAmount - manualOverrideTotal;
      const splitAmount = (remainingAmount / autoAdjustSplits.length).toFixed(2);
      const remainder = (remainingAmount - (splitAmount * autoAdjustSplits.length)).toFixed(2);

      autoAdjustSplits.forEach((split, index) => {
        split.amount = index === 0 
          ? (parseFloat(splitAmount) + parseFloat(remainder)).toFixed(2)
          : splitAmount;
      });
    }

    setSplits(updatedSplits);
    setEditingTravelerId(null);
    setEditAmount('');
    setError(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);

    try {
      // Validate
      if (!formData.totalAmount || parseFloat(formData.totalAmount) <= 0) {
        setError('Please enter a valid total amount');
        return;
      }

      if (!formData.travelGroupId && formData.individualTravelerIds.length === 0) {
        setError('Please select a travel group or individual travelers');
        return;
      }

      if (splits.length === 0) {
        setError('No travelers available for split');
        return;
      }

      // Check if splits total matches the total amount
      const splitsTotal = splits.reduce((sum, s) => sum + parseFloat(s.amount), 0);
      if (Math.abs(splitsTotal - parseFloat(formData.totalAmount)) > 0.01) {
        setError(`Splits total (${splitsTotal.toFixed(2)}) does not match total amount (${formData.totalAmount})`);
        return;
      }

      const payload = {
        bookingReference: formData.bookingReference,
        flightCompany: formData.flightCompany,
        totalAmount: parseFloat(formData.totalAmount),
        expenseDate: formData.expenseDate,
        travelId: travelId,
        travelGroupId: formData.travelGroupId || null,
        travelerIds: formData.individualTravelerIds.length > 0 ? formData.individualTravelerIds : null,
        travelerSplits: splits.map(s => ({
          travelerId: s.travelerId,
          amount: parseFloat(s.amount),
          manualOverride: s.manualOverride,
        })),
      };

      await createFlightCost(payload);
      onSuccess();
      onClose();
    } catch (err) {
      console.error('Error creating flight cost:', err);
      setError(err.response?.data?.message || 'Failed to create flight cost');
    }
  };

  const getAvailableIndividualTravelers = () => {
    if (formData.travelGroupId) {
      const group = travelGroups.find(g => g.id === formData.travelGroupId);
      if (group && group.travelerIds) {
        return travelers.filter(t => !group.travelerIds.includes(t.id));
      }
    }
    return travelers;
  };

  return (
    <Dialog open={open} onClose={onClose} maxWidth="md" fullWidth>
      <DialogTitle>Add Flight Cost</DialogTitle>
      <form onSubmit={handleSubmit}>
        <DialogContent>
          {error && (
            <Alert severity="error" sx={{ mb: 2 }} onClose={() => setError(null)}>
              {error}
            </Alert>
          )}

          <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
            <TextField
              label="Booking Reference"
              name="bookingReference"
              value={formData.bookingReference}
              onChange={handleInputChange}
              fullWidth
            />

            <TextField
              label="Flight Company"
              name="flightCompany"
              value={formData.flightCompany}
              onChange={handleInputChange}
              fullWidth
            />

            <TextField
              label="Total Amount"
              name="totalAmount"
              type="number"
              value={formData.totalAmount}
              onChange={handleInputChange}
              required
              fullWidth
              inputProps={{ step: '0.01', min: '0' }}
            />

            <TextField
              label="Date"
              name="expenseDate"
              type="date"
              value={formData.expenseDate}
              onChange={handleInputChange}
              required
              fullWidth
              InputLabelProps={{ shrink: true }}
            />

            <FormControl fullWidth>
              <InputLabel>Travel Group (Optional)</InputLabel>
              <Select
                name="travelGroupId"
                value={formData.travelGroupId}
                onChange={handleInputChange}
                label="Travel Group (Optional)"
              >
                <MenuItem value="">
                  <em>None</em>
                </MenuItem>
                {travelGroups.map(group => (
                  <MenuItem key={group.id} value={group.id}>
                    {group.name} ({group.travelerIds?.length || 0} travelers)
                  </MenuItem>
                ))}
              </Select>
            </FormControl>

            <FormControl fullWidth>
              <InputLabel>Individual Travelers (Optional)</InputLabel>
              <Select
                multiple
                value={formData.individualTravelerIds}
                onChange={handleIndividualTravelersChange}
                label="Individual Travelers (Optional)"
                renderValue={(selected) => (
                  <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 0.5 }}>
                    {selected.map((id) => {
                      const traveler = travelers.find(t => t.id === id);
                      return traveler ? (
                        <Chip key={id} label={`${traveler.firstName} ${traveler.lastName}`} size="small" />
                      ) : null;
                    })}
                  </Box>
                )}
              >
                {getAvailableIndividualTravelers().map(traveler => (
                  <MenuItem key={traveler.id} value={traveler.id}>
                    {traveler.firstName} {traveler.lastName}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>

            {splits.length > 0 && (
              <Box sx={{ mt: 2 }}>
                <Typography variant="h6" gutterBottom>
                  Cost Split per Traveler
                </Typography>
                <TableContainer component={Paper} variant="outlined">
                  <Table size="small">
                    <TableHead>
                      <TableRow>
                        <TableCell>Traveler</TableCell>
                        <TableCell align="right">Amount</TableCell>
                        <TableCell align="center">Override</TableCell>
                        <TableCell align="center">Actions</TableCell>
                      </TableRow>
                    </TableHead>
                    <TableBody>
                      {splits.map((split) => (
                        <TableRow key={split.travelerId}>
                          <TableCell>{split.travelerName}</TableCell>
                          <TableCell align="right">
                            {editingTravelerId === split.travelerId ? (
                              <TextField
                                size="small"
                                type="number"
                                value={editAmount}
                                onChange={(e) => setEditAmount(e.target.value)}
                                inputProps={{ step: '0.01', min: '0' }}
                                autoFocus
                              />
                            ) : (
                              formatCurrency(split.amount)
                            )}
                          </TableCell>
                          <TableCell align="center">
                            {split.manualOverride && (
                              <Chip label="Manual" size="small" color="primary" />
                            )}
                          </TableCell>
                          <TableCell align="center">
                            {editingTravelerId === split.travelerId ? (
                              <IconButton 
                                size="small" 
                                color="primary"
                                onClick={() => handleSaveEdit(split.travelerId)}
                              >
                                <CheckIcon />
                              </IconButton>
                            ) : (
                              <IconButton 
                                size="small" 
                                onClick={() => handleStartEdit(split.travelerId, split.amount)}
                              >
                                <EditIcon />
                              </IconButton>
                            )}
                          </TableCell>
                        </TableRow>
                      ))}
                    </TableBody>
                  </Table>
                </TableContainer>
                <Typography variant="caption" color="text.secondary" sx={{ mt: 1, display: 'block' }}>
                  Click the edit icon to manually override a traveler's amount. 
                  Non-overridden amounts will be automatically adjusted to match the total.
                </Typography>
              </Box>
            )}
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={onClose}>Cancel</Button>
          <Button type="submit" variant="contained" color="primary">
            Add Flight Cost
          </Button>
        </DialogActions>
      </form>
    </Dialog>
  );
}

export default FlightCostModal;
