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
  Chip,
  FormControl,
  InputLabel,
  Select,
  OutlinedInput,
  MenuItem,
} from '@mui/material';

import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import AddIcon from '@mui/icons-material/Add';
import LinkIcon from '@mui/icons-material/Link';
import VisibilityIcon from '@mui/icons-material/Visibility';
import { getTravels, createTravel, updateTravel, deleteTravel, getTravelGroups, getTravelers } from '../services/api';
import { formatDate } from '../utils/formatters';
import { countries } from '../data/countries';
import { Autocomplete, Link } from '@mui/material';
import { useNavigate } from 'react-router-dom';

function TravelList() {
  const navigate = useNavigate();
  const [travels, setTravels] = useState([]);
  const [groups, setGroups] = useState([]);
  const [travelers, setTravelers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [editingTravel, setEditingTravel] = useState(null);
  const [formData, setFormData] = useState({
    name: '',
    country: '',
    city: '',
    startDate: '',
    endDate: '',
    groupIds: [],
    travelerIds: []
  });

  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('sm'));

  useEffect(() => {
    fetchTravels();
    fetchGroups();
    fetchTravelers();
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
    
    // Validate end date is at least one day after start date
    if (formData.startDate && formData.endDate) {
      const start = new Date(formData.startDate);
      const end = new Date(formData.endDate);
      if (end <= start) {
        setError('End date must be at least one day after start date');
        return;
      }
    }
    
    try {
      if (editingTravel) {
        await updateTravel(editingTravel.id, formData);
      } else {
        await createTravel(formData);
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
      country: travel.country || '',
      city: travel.city || '',
      startDate: travel.startDate || '',
      endDate: travel.endDate || '',
      groupIds: travel.groupIds || [],
      travelerIds: travel.travelerIds || []
    });
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setEditingTravel(null);
    setFormData({
      name: '',
      country: '',
      city: '',
      startDate: '',
      endDate: '',
      groupIds: [],
      travelerIds: []
    });
  };

  const handleViewDetail = (travelId) => {
    navigate(`/travels/${travelId}`);
  };

  const getCountryFlag = (country) => {
    if (!country) return '';
    // Map of country names to country codes for flag emoji
    const countryToCode = {
      'Afghanistan': 'AF', 'Albania': 'AL', 'Algeria': 'DZ', 'Andorra': 'AD', 'Angola': 'AO',
      'Argentina': 'AR', 'Armenia': 'AM', 'Australia': 'AU', 'Austria': 'AT', 'Azerbaijan': 'AZ',
      'Bahamas': 'BS', 'Bahrain': 'BH', 'Bangladesh': 'BD', 'Barbados': 'BB', 'Belarus': 'BY',
      'Belgium': 'BE', 'Belize': 'BZ', 'Benin': 'BJ', 'Bhutan': 'BT', 'Bolivia': 'BO',
      'Bosnia and Herzegovina': 'BA', 'Botswana': 'BW', 'Brazil': 'BR', 'Brunei': 'BN', 'Bulgaria': 'BG',
      'Burkina Faso': 'BF', 'Burundi': 'BI', 'Cambodia': 'KH', 'Cameroon': 'CM', 'Canada': 'CA',
      'Central African Republic': 'CF', 'Chad': 'TD', 'Chile': 'CL', 'China': 'CN', 'Colombia': 'CO',
      'Congo': 'CG', 'Costa Rica': 'CR', 'Croatia': 'HR', 'Cuba': 'CU', 'Cyprus': 'CY',
      'Czech Republic': 'CZ', 'Denmark': 'DK', 'Dominican Republic': 'DO', 'Ecuador': 'EC', 'Egypt': 'EG',
      'El Salvador': 'SV', 'Estonia': 'EE', 'Ethiopia': 'ET', 'Fiji': 'FJ', 'Finland': 'FI',
      'France': 'FR', 'Gabon': 'GA', 'Gambia': 'GM', 'Georgia': 'GE', 'Germany': 'DE',
      'Ghana': 'GH', 'Greece': 'GR', 'Guatemala': 'GT', 'Guinea': 'GN', 'Guyana': 'GY',
      'Haiti': 'HT', 'Honduras': 'HN', 'Hungary': 'HU', 'Iceland': 'IS', 'India': 'IN',
      'Indonesia': 'ID', 'Iran': 'IR', 'Iraq': 'IQ', 'Ireland': 'IE', 'Israel': 'IL',
      'Italy': 'IT', 'Jamaica': 'JM', 'Japan': 'JP', 'Jordan': 'JO', 'Kazakhstan': 'KZ',
      'Kenya': 'KE', 'Kosovo': 'XK', 'Kuwait': 'KW', 'Kyrgyzstan': 'KG', 'Laos': 'LA',
      'Latvia': 'LV', 'Lebanon': 'LB', 'Lesotho': 'LS', 'Liberia': 'LR', 'Libya': 'LY',
      'Liechtenstein': 'LI', 'Lithuania': 'LT', 'Luxembourg': 'LU', 'Madagascar': 'MG', 'Malawi': 'MW',
      'Malaysia': 'MY', 'Maldives': 'MV', 'Mali': 'ML', 'Malta': 'MT', 'Mauritania': 'MR',
      'Mauritius': 'MU', 'Mexico': 'MX', 'Moldova': 'MD', 'Monaco': 'MC', 'Mongolia': 'MN',
      'Montenegro': 'ME', 'Morocco': 'MA', 'Mozambique': 'MZ', 'Myanmar': 'MM', 'Namibia': 'NA',
      'Nepal': 'NP', 'Netherlands': 'NL', 'New Zealand': 'NZ', 'Nicaragua': 'NI', 'Niger': 'NE',
      'Nigeria': 'NG', 'North Korea': 'KP', 'North Macedonia': 'MK', 'Norway': 'NO', 'Oman': 'OM',
      'Pakistan': 'PK', 'Palestine': 'PS', 'Panama': 'PA', 'Papua New Guinea': 'PG', 'Paraguay': 'PY',
      'Peru': 'PE', 'Philippines': 'PH', 'Poland': 'PL', 'Portugal': 'PT', 'Qatar': 'QA',
      'Romania': 'RO', 'Russia': 'RU', 'Rwanda': 'RW', 'Saint Lucia': 'LC', 'Samoa': 'WS',
      'San Marino': 'SM', 'Saudi Arabia': 'SA', 'Senegal': 'SN', 'Serbia': 'RS', 'Seychelles': 'SC',
      'Sierra Leone': 'SL', 'Singapore': 'SG', 'Slovakia': 'SK', 'Slovenia': 'SI', 'Solomon Islands': 'SB',
      'Somalia': 'SO', 'South Africa': 'ZA', 'South Korea': 'KR', 'South Sudan': 'SS', 'Spain': 'ES',
      'Sri Lanka': 'LK', 'Sudan': 'SD', 'Suriname': 'SR', 'Sweden': 'SE', 'Switzerland': 'CH',
      'Syria': 'SY', 'Taiwan': 'TW', 'Tajikistan': 'TJ', 'Tanzania': 'TZ', 'Thailand': 'TH',
      'Togo': 'TG', 'Tonga': 'TO', 'Trinidad and Tobago': 'TT', 'Tunisia': 'TN', 'Turkey': 'TR',
      'Turkmenistan': 'TM', 'Uganda': 'UG', 'Ukraine': 'UA', 'United Arab Emirates': 'AE',
      'United Kingdom': 'GB', 'United States': 'US', 'Uruguay': 'UY', 'Uzbekistan': 'UZ',
      'Vanuatu': 'VU', 'Vatican City': 'VA', 'Venezuela': 'VE', 'Vietnam': 'VN', 'Yemen': 'YE',
      'Zambia': 'ZM', 'Zimbabwe': 'ZW'
    };
    
    const code = countryToCode[country];
    if (!code) return '';
    
    // Convert country code to flag emoji
    const codePoints = code.toUpperCase().split('').map(char => 127397 + char.charCodeAt(0));
    return String.fromCodePoint(...codePoints);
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
                  {travel.country && (
                    <Typography variant="body2" color="text.secondary">
                      <strong>Country:</strong> {getCountryFlag(travel.country)} {travel.country}
                    </Typography>
                  )}
                  {travel.city && (
                    <Typography variant="body2" color="text.secondary">
                      <strong>City:</strong> {travel.city}
                      {travel.wikipediaLink && (
                        <Link 
                          href={travel.wikipediaLink} 
                          target="_blank" 
                          rel="noopener noreferrer" 
                          sx={{ ml: 1 }}
                        >
                          <LinkIcon fontSize="small" sx={{ verticalAlign: 'middle' }} />
                        </Link>
                      )}
                    </Typography>
                  )}
                  {travel.currency && (
                    <Typography variant="body2" color="text.secondary">
                      <strong>Currency:</strong> {travel.currency}
                    </Typography>
                  )}
                  {travel.officialLanguage && (
                    <Typography variant="body2" color="text.secondary">
                      <strong>Language:</strong> {travel.officialLanguage}
                    </Typography>
                  )}
                  <Typography variant="body2" color="text.secondary">
                    <strong>Dates:</strong> {formatDate(travel.startDate)} - {formatDate(travel.endDate)}
                  </Typography>
                </CardContent>
                <CardActions>
                  <IconButton size="small" color="info" onClick={() => handleViewDetail(travel.id)}>
                    <VisibilityIcon />
                  </IconButton>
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
                <TableCell>Country/City</TableCell>
                <TableCell>Info</TableCell>
                <TableCell>Start Date</TableCell>
                <TableCell>End Date</TableCell>
                <TableCell align="right">Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {travels.map((travel) => (
                <TableRow key={travel.id} hover>
                  <TableCell>{travel.id}</TableCell>
                  <TableCell>{travel.name}</TableCell>
                  <TableCell>
                    <Box>
                      {getCountryFlag(travel.country)} {travel.country}
                    </Box>
                    <Box display="flex" alignItems="center">
                      {travel.city}
                      {travel.wikipediaLink && (
                        <Link 
                          href={travel.wikipediaLink} 
                          target="_blank" 
                          rel="noopener noreferrer" 
                          sx={{ ml: 0.5 }}
                        >
                          <LinkIcon fontSize="small" />
                        </Link>
                      )}
                    </Box>
                  </TableCell>
                  <TableCell>
                    {travel.currency && <Box>{travel.currency}</Box>}
                    {travel.officialLanguage && <Box>{travel.officialLanguage}</Box>}
                  </TableCell>
                  <TableCell>{formatDate(travel.startDate)}</TableCell>
                  <TableCell>{formatDate(travel.endDate)}</TableCell>
                  <TableCell align="right">
                    <IconButton size="small" color="info" onClick={() => handleViewDetail(travel.id)}>
                      <VisibilityIcon />
                    </IconButton>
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
            <Autocomplete
              options={countries}
              value={formData.country}
              onChange={(e, newValue) => setFormData({ ...formData, country: newValue || '' })}
              renderOption={(props, option) => (
                <Box component="li" {...props}>
                  {getCountryFlag(option)} {option}
                </Box>
              )}
              renderInput={(params) => (
                <TextField
                  {...params}
                  margin="dense"
                  label="Country"
                  fullWidth
                  required
                  InputProps={{
                    ...params.InputProps,
                    startAdornment: formData.country && (
                      <Box sx={{ mr: 1, display: 'flex', alignItems: 'center' }}>
                        {getCountryFlag(formData.country)}
                      </Box>
                    ),
                  }}
                />
              )}
              freeSolo
            />
            <TextField
              margin="dense"
              label="City"
              type="text"
              fullWidth
              required
              value={formData.city}
              onChange={(e) => setFormData({ ...formData, city: e.target.value })}
            />
            <TextField
              margin="dense"
              label="Start Date"
              type="date"
              fullWidth
              required
              InputLabelProps={{ shrink: true }}
              inputProps={{ min: new Date().toISOString().split('T')[0] }}
              value={formData.startDate}
              onChange={(e) => setFormData({ ...formData, startDate: e.target.value })}
              helperText="Must be today or in the future"
            />
            <TextField
              margin="dense"
              label="End Date"
              type="date"
              fullWidth
              required
              InputLabelProps={{ shrink: true }}
              inputProps={{ 
                min: formData.startDate 
                  ? new Date(new Date(formData.startDate).getTime() + 86400000).toISOString().split('T')[0]
                  : new Date(Date.now() + 86400000).toISOString().split('T')[0] 
              }}
              value={formData.endDate}
              onChange={(e) => setFormData({ ...formData, endDate: e.target.value })}
              helperText="Must be at least one day after start date"
            />
            <FormControl fullWidth margin="dense" sx={{ mt: 2 }}>
              <InputLabel>Travel Groups</InputLabel>
              <Select
                multiple
                value={formData.groupIds}
                onChange={(e) => setFormData({ ...formData, groupIds: e.target.value })}
                input={<OutlinedInput label="Travel Groups" />}
                renderValue={(selected) => (
                  <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 0.5 }}>
                    {selected.map((value) => {
                      const group = groups.find(g => g.id === value);
                      return <Chip key={value} label={group ? group.name : value} />;
                    })}
                  </Box>
                )}
              >
                {groups.map((group) => (
                  <MenuItem key={group.id} value={group.id}>
                    {group.name}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>
            <FormControl fullWidth margin="dense">
              <InputLabel>Individual Travelers</InputLabel>
              <Select
                multiple
                value={formData.travelerIds}
                onChange={(e) => setFormData({ ...formData, travelerIds: e.target.value })}
                input={<OutlinedInput label="Individual Travelers" />}
                renderValue={(selected) => (
                  <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 0.5 }}>
                    {selected.map((value) => {
                      const traveler = travelers.find(t => t.id === value);
                      return <Chip key={value} label={traveler ? `${traveler.firstName} ${traveler.lastName}` : value} />;
                    })}
                  </Box>
                )}
              >
                {travelers.map((traveler) => (
                  <MenuItem key={traveler.id} value={traveler.id}>
                    {traveler.firstName} {traveler.lastName} - {traveler.email}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>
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
