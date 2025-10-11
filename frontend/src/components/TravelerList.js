import React, { useState, useEffect } from 'react';
import {
  Typography,
  Button,
  Box,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  IconButton,
  Alert,
  CircularProgress,
  useMediaQuery,
  useTheme,
  Card,
  CardContent,
  CardActions,
  MenuItem,
  Grid,
} from '@mui/material';

import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import AddIcon from '@mui/icons-material/Add';
import { getTravelers, createTraveler, updateTraveler, deleteTraveler, getTravels } from '../services/api';

function TravelerList() {
  const [travelers, setTravelers] = useState([]);
  const [travels, setTravels] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [editingTraveler, setEditingTraveler] = useState(null);
  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    dateOfBirth: '',
    passportNumber: '',
    passportExpiry: '',
    idCardNumber: '',
    idCardExpiry: '',
    travelId: ''
  });

  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('sm'));

  useEffect(() => {
    fetchTravelers();
    fetchTravels();
  }, []);

  const fetchTravelers = async () => {
    try {
      setLoading(true);
      const response = await getTravelers();
      setTravelers(response.data);
      setError(null);
    } catch (err) {
      setError('Failed to fetch travelers');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const fetchTravels = async () => {
    try {
      const response = await getTravels();
      setTravels(response.data);
    } catch (err) {
      console.error('Failed to fetch travels', err);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const data = {
        ...formData,
        travelId: parseInt(formData.travelId)
      };
      if (editingTraveler) {
        await updateTraveler(editingTraveler.id, data);
      } else {
        await createTraveler(data);
      }
      fetchTravelers();
      handleCloseModal();
    } catch (err) {
      setError('Failed to save traveler');
      console.error(err);
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this traveler?')) {
      try {
        await deleteTraveler(id);
        fetchTravelers();
      } catch (err) {
        setError('Failed to delete traveler');
        console.error(err);
      }
    }
  };

  const handleEdit = (traveler) => {
    setEditingTraveler(traveler);
    setFormData({
      firstName: traveler.firstName,
      lastName: traveler.lastName,
      email: traveler.email,
      phone: traveler.phone || '',
      dateOfBirth: traveler.dateOfBirth || '',
      passportNumber: traveler.passportNumber || '',
      passportExpiry: traveler.passportExpiry || '',
      idCardNumber: traveler.idCardNumber || '',
      idCardExpiry: traveler.idCardExpiry || '',
      travelId: traveler.travelId
    });
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setEditingTraveler(null);
    setFormData({
      firstName: '',
      lastName: '',
      email: '',
      phone: '',
      dateOfBirth: '',
      passportNumber: '',
      passportExpiry: '',
      idCardNumber: '',
      idCardExpiry: '',
      travelId: ''
    });
  };

  const getTravelName = (travelId) => {
    const travel = travels.find(t => t.id === travelId);
    return travel ? travel.name : 'N/A';
  };

  if (loading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="200px">
        <CircularProgress />
      </Box>
    );
  }

  return (
    <Box>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={3}>
        <Typography variant="h4" component="h1">
          Travelers
        </Typography>
        <Button
          variant="contained"
          color="primary"
          startIcon={<AddIcon />}
          onClick={() => setShowModal(true)}
        >
          {isMobile ? 'Add' : 'Add Traveler'}
        </Button>
      </Box>

      {error && (
        <Alert severity="error" sx={{ mb: 2 }} onClose={() => setError(null)}>
          {error}
        </Alert>
      )}

      {travelers.length === 0 ? (
        <Paper elevation={2} sx={{ p: 4, textAlign: 'center' }}>
          <Typography variant="body1" color="text.secondary">
            No travelers yet. Add your first traveler!
          </Typography>
        </Paper>
      ) : isMobile ? (
        <Grid container spacing={2}>
          {travelers.map((traveler) => (
            <Grid item xs={12} key={traveler.id}>
              <Card>
                <CardContent>
                  <Typography variant="h6" gutterBottom>
                    {traveler.firstName} {traveler.lastName}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    <strong>Email:</strong> {traveler.email}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    <strong>Phone:</strong> {traveler.phone || 'N/A'}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    <strong>Travel:</strong> {getTravelName(traveler.travelId)}
                  </Typography>
                </CardContent>
                <CardActions>
                  <IconButton size="small" color="primary" onClick={() => handleEdit(traveler)}>
                    <EditIcon />
                  </IconButton>
                  <IconButton size="small" color="error" onClick={() => handleDelete(traveler.id)}>
                    <DeleteIcon />
                  </IconButton>
                </CardActions>
              </Card>
            </Grid>
          ))}
        </Grid>
      ) : (
        <TableContainer component={Paper}>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>ID</TableCell>
                <TableCell>Name</TableCell>
                <TableCell>Email</TableCell>
                <TableCell>Phone</TableCell>
                <TableCell>Travel</TableCell>
                <TableCell align="right">Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {travelers.map((traveler) => (
                <TableRow key={traveler.id} hover>
                  <TableCell>{traveler.id}</TableCell>
                  <TableCell>{traveler.firstName} {traveler.lastName}</TableCell>
                  <TableCell>{traveler.email}</TableCell>
                  <TableCell>{traveler.phone || 'N/A'}</TableCell>
                  <TableCell>{getTravelName(traveler.travelId)}</TableCell>
                  <TableCell align="right">
                    <IconButton size="small" color="primary" onClick={() => handleEdit(traveler)}>
                      <EditIcon />
                    </IconButton>
                    <IconButton size="small" color="error" onClick={() => handleDelete(traveler.id)}>
                      <DeleteIcon />
                    </IconButton>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}

      <Dialog open={showModal} onClose={handleCloseModal} maxWidth="sm" fullWidth>
        <DialogTitle>
          {editingTraveler ? 'Edit Traveler' : 'Add Traveler'}
        </DialogTitle>
        <form onSubmit={handleSubmit}>
          <DialogContent>
            <Grid container spacing={2}>
              <Grid item xs={12} sm={6}>
                <TextField
                  autoFocus
                  margin="dense"
                  label="First Name"
                  type="text"
                  fullWidth
                  required
                  value={formData.firstName}
                  onChange={(e) => setFormData({ ...formData, firstName: e.target.value })}
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  margin="dense"
                  label="Last Name"
                  type="text"
                  fullWidth
                  required
                  value={formData.lastName}
                  onChange={(e) => setFormData({ ...formData, lastName: e.target.value })}
                />
              </Grid>
              <Grid item xs={12}>
                <TextField
                  margin="dense"
                  label="Email"
                  type="email"
                  fullWidth
                  required
                  value={formData.email}
                  onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                />
              </Grid>
              <Grid item xs={12}>
                <TextField
                  margin="dense"
                  label="Phone"
                  type="tel"
                  fullWidth
                  value={formData.phone}
                  onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
                />
              </Grid>
              <Grid item xs={12}>
                <TextField
                  margin="dense"
                  label="Date of Birth"
                  type="date"
                  fullWidth
                  InputLabelProps={{ shrink: true }}
                  value={formData.dateOfBirth}
                  onChange={(e) => setFormData({ ...formData, dateOfBirth: e.target.value })}
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  margin="dense"
                  label="Passport Number"
                  type="text"
                  fullWidth
                  value={formData.passportNumber}
                  onChange={(e) => setFormData({ ...formData, passportNumber: e.target.value })}
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  margin="dense"
                  label="Passport Expiry"
                  type="date"
                  fullWidth
                  InputLabelProps={{ shrink: true }}
                  value={formData.passportExpiry}
                  onChange={(e) => setFormData({ ...formData, passportExpiry: e.target.value })}
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  margin="dense"
                  label="ID Card Number"
                  type="text"
                  fullWidth
                  value={formData.idCardNumber}
                  onChange={(e) => setFormData({ ...formData, idCardNumber: e.target.value })}
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  margin="dense"
                  label="ID Card Expiry"
                  type="date"
                  fullWidth
                  InputLabelProps={{ shrink: true }}
                  value={formData.idCardExpiry}
                  onChange={(e) => setFormData({ ...formData, idCardExpiry: e.target.value })}
                />
              </Grid>
              <Grid item xs={12}>
                <TextField
                  margin="dense"
                  label="Travel"
                  select
                  fullWidth
                  required
                  value={formData.travelId}
                  onChange={(e) => setFormData({ ...formData, travelId: e.target.value })}
                >
                  <MenuItem value="">Select a travel</MenuItem>
                  {travels.map((travel) => (
                    <MenuItem key={travel.id} value={travel.id}>
                      {travel.name}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
            </Grid>
          </DialogContent>
          <DialogActions>
            <Button onClick={handleCloseModal}>Cancel</Button>
            <Button type="submit" variant="contained" color="primary">
              {editingTraveler ? 'Update' : 'Create'}
            </Button>
          </DialogActions>
        </form>
      </Dialog>
    </Box>
  );
}

export default TravelerList;
