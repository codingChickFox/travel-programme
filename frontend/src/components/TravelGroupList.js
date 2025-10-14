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
  Grid,
  List,
  ListItem,
  ListItemText,
  ListItemSecondaryAction,
  Chip,
  MenuItem,
  Select,
  FormControl,
  InputLabel,
} from '@mui/material';

import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import AddIcon from '@mui/icons-material/Add';
import PeopleIcon from '@mui/icons-material/People';
import { getTravelGroups, createTravelGroup, updateTravelGroup, deleteTravelGroup, getTravelers, addTravelerToGroup, removeTravelerFromGroup } from '../services/api';

function TravelGroupList() {
  const [groups, setGroups] = useState([]);
  const [travelers, setTravelers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [showTravelerModal, setShowTravelerModal] = useState(false);
  const [editingGroup, setEditingGroup] = useState(null);
  const [managingGroup, setManagingGroup] = useState(null);
  const [selectedTravelerId, setSelectedTravelerId] = useState('');
  const [formData, setFormData] = useState({
    name: '',
    description: ''
  });

  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('sm'));

  useEffect(() => {
    fetchGroups();
    fetchTravelers();
  }, []);

  const fetchGroups = async () => {
    try {
      setLoading(true);
      const response = await getTravelGroups();
      setGroups(response.data);
      setError(null);
    } catch (err) {
      setError('Failed to fetch travel groups');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const fetchTravelers = async () => {
    try {
      const response = await getTravelers();
      setTravelers(response.data);
    } catch (err) {
      console.error('Failed to fetch travelers', err);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingGroup) {
        await updateTravelGroup(editingGroup.id, formData);
      } else {
        await createTravelGroup(formData);
      }
      fetchGroups();
      handleCloseModal();
    } catch (err) {
      setError('Failed to save travel group');
      console.error(err);
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this travel group?')) {
      try {
        await deleteTravelGroup(id);
        fetchGroups();
      } catch (err) {
        setError('Failed to delete travel group');
        console.error(err);
      }
    }
  };

  const handleEdit = (group) => {
    setEditingGroup(group);
    setFormData({
      name: group.name,
      description: group.description || ''
    });
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setEditingGroup(null);
    setFormData({ name: '', description: '' });
  };

  const handleManageTravelers = (group) => {
    setManagingGroup(group);
    setShowTravelerModal(true);
  };

  const handleCloseTravelerModal = () => {
    setShowTravelerModal(false);
    setManagingGroup(null);
    setSelectedTravelerId('');
  };

  const handleAddTraveler = async () => {
    if (!selectedTravelerId || !managingGroup) return;
    try {
      await addTravelerToGroup(managingGroup.id, selectedTravelerId);
      await fetchGroups();
      await fetchTravelers();
      setSelectedTravelerId('');
      setError(null);
    } catch (err) {
      setError('Failed to add traveler to group. They may already be in this group.');
      console.error(err);
    }
  };

  const handleRemoveTraveler = async (travelerId) => {
    if (!managingGroup) return;
    if (window.confirm('Are you sure you want to remove this traveler from the group?')) {
      try {
        await removeTravelerFromGroup(managingGroup.id, travelerId);
        await fetchGroups();
        await fetchTravelers();
        setError(null);
      } catch (err) {
        setError('Failed to remove traveler from group');
        console.error(err);
      }
    }
  };

  const getGroupTravelers = (group) => {
    if (!group.travelerIds || group.travelerIds.length === 0) return [];
    return travelers.filter(t => group.travelerIds.includes(t.id));
  };

  const getAvailableTravelers = () => {
    if (!managingGroup || !managingGroup.travelerIds) return travelers;
    return travelers.filter(t => !managingGroup.travelerIds.includes(t.id));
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
          Travel Groups
        </Typography>
        <Button
          variant="contained"
          color="primary"
          startIcon={<AddIcon />}
          onClick={() => setShowModal(true)}
        >
          {isMobile ? 'Add' : 'Add Travel Group'}
        </Button>
      </Box>

      {error && (
        <Alert severity="error" sx={{ mb: 2 }} onClose={() => setError(null)}>
          {error}
        </Alert>
      )}

      {groups.length === 0 ? (
        <Paper elevation={2} sx={{ p: 4, textAlign: 'center' }}>
          <Typography variant="body1" color="text.secondary">
            No travel groups yet. Create your first travel group!
          </Typography>
        </Paper>
      ) : isMobile ? (
        <Grid container spacing={2}>
          {groups.map((group) => (
            <Grid item xs={12} key={group.id}>
              <Card>
                <CardContent>
                  <Typography variant="h6" gutterBottom>
                    {group.name}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    {group.description || 'No description'}
                  </Typography>
                  <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                    <strong>Travelers:</strong>
                  </Typography>
                  {group.travelerIds && group.travelerIds.length > 0 ? (
                    <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 0.5, mt: 0.5 }}>
                      {getGroupTravelers(group).map((traveler) => (
                        <Chip 
                          key={traveler.id} 
                          label={`${traveler.firstName} ${traveler.lastName}`} 
                          size="small" 
                        />
                      ))}
                    </Box>
                  ) : (
                    <Typography variant="body2" color="text.secondary">
                      None
                    </Typography>
                  )}
                </CardContent>
                <CardActions>
                  <IconButton size="small" color="info" onClick={() => handleManageTravelers(group)}>
                    <PeopleIcon />
                  </IconButton>
                  <IconButton size="small" color="primary" onClick={() => handleEdit(group)}>
                    <EditIcon />
                  </IconButton>
                  <IconButton size="small" color="error" onClick={() => handleDelete(group.id)}>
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
                <TableCell>Description</TableCell>
                <TableCell>Travelers</TableCell>
                <TableCell align="right">Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {groups.map((group) => (
                <TableRow key={group.id} hover>
                  <TableCell>{group.id}</TableCell>
                  <TableCell>{group.name}</TableCell>
                  <TableCell>{group.description || 'N/A'}</TableCell>
                  <TableCell>
                    {group.travelerIds && group.travelerIds.length > 0 ? (
                      <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 0.5 }}>
                        {getGroupTravelers(group).map((traveler) => (
                          <Chip 
                            key={traveler.id} 
                            label={`${traveler.firstName} ${traveler.lastName}`} 
                            size="small" 
                          />
                        ))}
                      </Box>
                    ) : (
                      'None'
                    )}
                  </TableCell>
                  <TableCell align="right">
                    <IconButton size="small" color="info" onClick={() => handleManageTravelers(group)}>
                      <PeopleIcon />
                    </IconButton>
                    <IconButton size="small" color="primary" onClick={() => handleEdit(group)}>
                      <EditIcon />
                    </IconButton>
                    <IconButton size="small" color="error" onClick={() => handleDelete(group.id)}>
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
          {editingGroup ? 'Edit Travel Group' : 'Add Travel Group'}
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
              {editingGroup ? 'Update' : 'Create'}
            </Button>
          </DialogActions>
        </form>
      </Dialog>

      <Dialog open={showTravelerModal} onClose={handleCloseTravelerModal} maxWidth="md" fullWidth>
        <DialogTitle>
          Manage Travelers - {managingGroup?.name}
        </DialogTitle>
        <DialogContent>
          <Box sx={{ mb: 3, mt: 2 }}>
            <Typography variant="h6" gutterBottom>
              Add Traveler to Group
            </Typography>
            <Box sx={{ display: 'flex', gap: 2, alignItems: 'center' }}>
              <FormControl fullWidth>
                <InputLabel>Select Traveler</InputLabel>
                <Select
                  value={selectedTravelerId}
                  onChange={(e) => setSelectedTravelerId(e.target.value)}
                  label="Select Traveler"
                >
                  {getAvailableTravelers().map((traveler) => (
                    <MenuItem key={traveler.id} value={traveler.id}>
                      {traveler.firstName} {traveler.lastName} - {traveler.email}
                    </MenuItem>
                  ))}
                </Select>
              </FormControl>
              <Button 
                variant="contained" 
                color="primary"
                onClick={handleAddTraveler}
                disabled={!selectedTravelerId}
              >
                Add
              </Button>
            </Box>
          </Box>

          <Typography variant="h6" gutterBottom>
            Current Travelers ({managingGroup?.travelerIds?.length || 0})
          </Typography>
          {managingGroup && managingGroup.travelerIds && managingGroup.travelerIds.length > 0 ? (
            <List>
              {getGroupTravelers(managingGroup).map((traveler) => (
                <ListItem key={traveler.id}>
                  <ListItemText
                    primary={`${traveler.firstName} ${traveler.lastName}`}
                    secondary={traveler.email}
                  />
                  <ListItemSecondaryAction>
                    <IconButton edge="end" color="error" onClick={() => handleRemoveTraveler(traveler.id)}>
                      <DeleteIcon />
                    </IconButton>
                  </ListItemSecondaryAction>
                </ListItem>
              ))}
            </List>
          ) : (
            <Typography variant="body2" color="text.secondary">
              No travelers in this group yet.
            </Typography>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={handleCloseTravelerModal}>Close</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}

export default TravelGroupList;
