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
import { getTravels, createTravel, updateTravel, deleteTravel, getTravelGroups } from '../services/api';
import { formatDate } from '../utils/formatters';

function TravelList() {
  const [travels, setTravels] = useState([]);
  const [groups, setGroups] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [editingTravel, setEditingTravel] = useState(null);
  const [formData, setFormData] = useState({
    name: '',
    destination: '',
    startDate: '',
    endDate: '',
    description: '',
    travelGroupId: ''
  });

  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('sm'));

  useEffect(() => {
    fetchTravels();
    fetchGroups();
  }, []);

  const fetchTravels = async () => {
    try {
      setLoading(true);
      const response = await getTravels();
      setTravels(response.data);
      setError(null);
    } catch (err) {
      setError('Failed to fetch travels');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const fetchGroups = async () => {
    try {
      const response = await getTravelGroups();
      setGroups(response.data);
    } catch (err) {
      console.error('Failed to fetch groups', err);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const data = {
        ...formData,
        travelGroupId: formData.travelGroupId ? parseInt(formData.travelGroupId) : null
      };
      if (editingTravel) {
        await updateTravel(editingTravel.id, data);
      } else {
        await createTravel(data);
      }
      fetchTravels();
      handleCloseModal();
    } catch (err) {
      setError('Failed to save travel');
      console.error(err);
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this travel?')) {
      try {
        await deleteTravel(id);
        fetchTravels();
      } catch (err) {
        setError('Failed to delete travel');
        console.error(err);
      }
    }
  };

  const handleEdit = (travel) => {
    setEditingTravel(travel);
    setFormData({
      name: travel.name,
      destination: travel.destination || '',
      startDate: travel.startDate || '',
      endDate: travel.endDate || '',
      description: travel.description || '',
      travelGroupId: travel.travelGroupId || ''
    });
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setEditingTravel(null);
    setFormData({
      name: '',
      destination: '',
      startDate: '',
      endDate: '',
      description: '',
      travelGroupId: ''
    });
  };

  const getGroupName = (groupId) => {
    const group = groups.find(g => g.id === groupId);
    return group ? group.name : 'N/A';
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
          Travels
        </Typography>
        <Button
          variant="contained"
          color="primary"
          startIcon={<AddIcon />}
          onClick={() => setShowModal(true)}
        >
          {isMobile ? 'Add' : 'Add Travel'}
        </Button>
      </Box>

      {error && (
        <Alert severity="error" sx={{ mb: 2 }} onClose={() => setError(null)}>
          {error}
        </Alert>
      )}

      {travels.length === 0 ? (
        <Paper elevation={2} sx={{ p: 4, textAlign: 'center' }}>
          <Typography variant="body1" color="text.secondary">
            No travels yet. Create your first travel!
          </Typography>
        </Paper>
      ) : isMobile ? (
        <Grid container spacing={2}>
          {travels.map((travel) => (
            <Grid item xs={12} key={travel.id}>
              <Card>
                <CardContent>
                  <Typography variant="h6" gutterBottom>
                    {travel.name}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    <strong>Destination:</strong> {travel.destination || 'N/A'}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    <strong>Dates:</strong> {formatDate(travel.startDate)} - {formatDate(travel.endDate)}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    <strong>Group:</strong> {getGroupName(travel.travelGroupId)}
                  </Typography>
                </CardContent>
                <CardActions>
                  <IconButton size="small" color="primary" onClick={() => handleEdit(travel)}>
                    <EditIcon />
                  </IconButton>
                  <IconButton size="small" color="error" onClick={() => handleDelete(travel.id)}>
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
                <TableCell>Destination</TableCell>
                <TableCell>Start Date</TableCell>
                <TableCell>End Date</TableCell>
                <TableCell>Group</TableCell>
                <TableCell align="right">Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {travels.map((travel) => (
                <TableRow key={travel.id} hover>
                  <TableCell>{travel.id}</TableCell>
                  <TableCell>{travel.name}</TableCell>
                  <TableCell>{travel.destination || 'N/A'}</TableCell>
                  <TableCell>{formatDate(travel.startDate)}</TableCell>
                  <TableCell>{formatDate(travel.endDate)}</TableCell>
                  <TableCell>{getGroupName(travel.travelGroupId)}</TableCell>
                  <TableCell align="right">
                    <IconButton size="small" color="primary" onClick={() => handleEdit(travel)}>
                      <EditIcon />
                    </IconButton>
                    <IconButton size="small" color="error" onClick={() => handleDelete(travel.id)}>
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
          {editingTravel ? 'Edit Travel' : 'Add Travel'}
        </DialogTitle>
        <form onSubmit={handleSubmit}>
          <DialogContent>
            <TextField
              autoFocus
              margin="dense"
              label="Name"
              type="text"
              fullWidth
              required
              value={formData.name}
              onChange={(e) => setFormData({ ...formData, name: e.target.value })}
            />
            <TextField
              margin="dense"
              label="Destination"
              type="text"
              fullWidth
              value={formData.destination}
              onChange={(e) => setFormData({ ...formData, destination: e.target.value })}
            />
            <TextField
              margin="dense"
              label="Start Date"
              type="date"
              fullWidth
              InputLabelProps={{ shrink: true }}
              value={formData.startDate}
              onChange={(e) => setFormData({ ...formData, startDate: e.target.value })}
            />
            <TextField
              margin="dense"
              label="End Date"
              type="date"
              fullWidth
              InputLabelProps={{ shrink: true }}
              value={formData.endDate}
              onChange={(e) => setFormData({ ...formData, endDate: e.target.value })}
            />
            <TextField
              margin="dense"
              label="Travel Group"
              select
              fullWidth
              value={formData.travelGroupId}
              onChange={(e) => setFormData({ ...formData, travelGroupId: e.target.value })}
            >
              <MenuItem value="">Select a group (optional)</MenuItem>
              {groups.map((group) => (
                <MenuItem key={group.id} value={group.id}>
                  {group.name}
                </MenuItem>
              ))}
            </TextField>
            <TextField
              margin="dense"
              label="Description"
              type="text"
              fullWidth
              multiline
              rows={3}
              value={formData.description}
              onChange={(e) => setFormData({ ...formData, description: e.target.value })}
            />
          </DialogContent>
          <DialogActions>
            <Button onClick={handleCloseModal}>Cancel</Button>
            <Button type="submit" variant="contained" color="primary">
              {editingTravel ? 'Update' : 'Create'}
            </Button>
          </DialogActions>
        </form>
      </Dialog>
    </Box>
  );
}

export default TravelList;
