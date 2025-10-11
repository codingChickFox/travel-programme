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
import LinkIcon from '@mui/icons-material/Link';
import { getTravels, createTravel, updateTravel, deleteTravel, getTravelGroups } from '../services/api';
import { formatDate } from '../utils/formatters';
import { countries } from '../data/countries';
import { Autocomplete, Link } from '@mui/material';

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
    country: '',
    city: '',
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
      country: travel.country || '',
      city: travel.city || '',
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
      country: '',
      city: '',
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
                  {travel.destination && (
                    <Typography variant="body2" color="text.secondary">
                      <strong>Destination:</strong> {travel.destination}
                    </Typography>
                  )}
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
                <TableCell>Country/City</TableCell>
                <TableCell>Info</TableCell>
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
                  <TableCell>
                    {travel.country && (
                      <Box>
                        {getCountryFlag(travel.country)} {travel.country}
                      </Box>
                    )}
                    {travel.city && (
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
                    )}
                    {!travel.country && !travel.city && (travel.destination || 'N/A')}
                  </TableCell>
                  <TableCell>
                    {travel.currency && <Box>{travel.currency}</Box>}
                    {travel.officialLanguage && <Box>{travel.officialLanguage}</Box>}
                  </TableCell>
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
            <Autocomplete
              options={countries}
              value={formData.country}
              onChange={(e, newValue) => setFormData({ ...formData, country: newValue || '' })}
              renderInput={(params) => (
                <TextField
                  {...params}
                  margin="dense"
                  label="Country"
                  fullWidth
                />
              )}
              freeSolo
            />
            <TextField
              margin="dense"
              label="City"
              type="text"
              fullWidth
              value={formData.city}
              onChange={(e) => setFormData({ ...formData, city: e.target.value })}
            />
            <TextField
              margin="dense"
              label="Destination (legacy)"
              type="text"
              fullWidth
              value={formData.destination}
              onChange={(e) => setFormData({ ...formData, destination: e.target.value })}
              helperText="Use Country and City fields above instead"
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
