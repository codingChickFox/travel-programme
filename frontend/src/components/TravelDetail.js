import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  Typography,
  Button,
  Box,
  CircularProgress,
  Alert,
  Card,
  CardContent,
  Grid,
  Chip,
} from '@mui/material';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import FlightIcon from '@mui/icons-material/Flight';
import { getTravelDetail, getTravelGroups, getTravelers } from '../services/api';
import { formatDate } from '../utils/formatters';
import FlightCostModal from './FlightCostModal';

function TravelDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [travel, setTravel] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showFlightCostModal, setShowFlightCostModal] = useState(false);
  const [travelGroups, setTravelGroups] = useState([]);
  const [travelers, setTravelers] = useState([]);

  useEffect(() => {
    fetchTravelDetail();
    fetchTravelGroups();
    fetchTravelers();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  const fetchTravelDetail = async () => {
    try {
      setLoading(true);
      const response = await getTravelDetail(id);
      setTravel(response.data);
      setError(null);
    } catch (err) {
      setError('Failed to fetch travel details');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const fetchTravelGroups = async () => {
    try {
      const response = await getTravelGroups();
      setTravelGroups(response.data);
    } catch (err) {
      console.error('Failed to fetch travel groups:', err);
    }
  };

  const fetchTravelers = async () => {
    try {
      const response = await getTravelers();
      setTravelers(response.data);
    } catch (err) {
      console.error('Failed to fetch travelers:', err);
    }
  };

  const handleFlightCostSuccess = () => {
    // Refresh travel details after adding flight cost
    fetchTravelDetail();
  };

  if (loading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="400px">
        <CircularProgress />
      </Box>
    );
  }

  if (error || !travel) {
    return (
      <Box>
        <Alert severity="error">{error || 'Travel not found'}</Alert>
        <Button
          variant="contained"
          startIcon={<ArrowBackIcon />}
          onClick={() => navigate('/travels')}
          sx={{ mt: 2 }}
        >
          Back to Travels
        </Button>
      </Box>
    );
  }

  return (
    <Box>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={3}>
        <Typography variant="h4" component="h1">
          {travel.name}
        </Typography>
        <Box sx={{ display: 'flex', gap: 1 }}>
          <Button
            variant="contained"
            color="primary"
            startIcon={<FlightIcon />}
            onClick={() => setShowFlightCostModal(true)}
          >
            Add Flight Cost
          </Button>
          <Button
            variant="outlined"
            startIcon={<ArrowBackIcon />}
            onClick={() => navigate('/travels')}
          >
            Back
          </Button>
        </Box>
      </Box>

      <Grid container spacing={3}>
        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Travel Information
              </Typography>
              <Box sx={{ mt: 2 }}>
                <Typography variant="body1">
                  <strong>Country:</strong> {travel.country}
                </Typography>
                <Typography variant="body1">
                  <strong>City:</strong> {travel.city}
                </Typography>
                <Typography variant="body1">
                  <strong>Start Date:</strong> {formatDate(travel.startDate)}
                </Typography>
                <Typography variant="body1">
                  <strong>End Date:</strong> {formatDate(travel.endDate)}
                </Typography>
                {travel.currency && (
                  <Typography variant="body1">
                    <strong>Currency:</strong> {travel.currency}
                  </Typography>
                )}
                {travel.officialLanguage && (
                  <Typography variant="body1">
                    <strong>Language:</strong> {travel.officialLanguage}
                  </Typography>
                )}
                {travel.wikipediaLink && (
                  <Typography variant="body1">
                    <strong>Wikipedia:</strong>{' '}
                    <a href={travel.wikipediaLink} target="_blank" rel="noopener noreferrer">
                      View
                    </a>
                  </Typography>
                )}
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Travel Groups ({travel.groups?.length || 0})
              </Typography>
              {travel.groups && travel.groups.length > 0 ? (
                <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1, mt: 2 }}>
                  {travel.groups.map((group) => (
                    <Chip
                      key={group.id}
                      label={group.name}
                      color="primary"
                      variant="outlined"
                    />
                  ))}
                </Box>
              ) : (
                <Typography variant="body2" color="text.secondary" sx={{ mt: 2 }}>
                  No groups assigned to this travel.
                </Typography>
              )}
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Individual Travelers ({travel.travelers?.length || 0})
              </Typography>
              {travel.travelers && travel.travelers.length > 0 ? (
                <Grid container spacing={2} sx={{ mt: 1 }}>
                  {travel.travelers.map((traveler) => (
                    <Grid item xs={12} sm={6} md={4} key={traveler.id}>
                      <Card variant="outlined">
                        <CardContent>
                          <Typography variant="subtitle1" fontWeight="bold">
                            {traveler.firstName} {traveler.lastName}
                          </Typography>
                          {traveler.email && (
                            <Typography variant="body2" color="text.secondary">
                              {traveler.email}
                            </Typography>
                          )}
                          {traveler.phone && (
                            <Typography variant="body2" color="text.secondary">
                              {traveler.phone}
                            </Typography>
                          )}
                        </CardContent>
                      </Card>
                    </Grid>
                  ))}
                </Grid>
              ) : (
                <Typography variant="body2" color="text.secondary" sx={{ mt: 2 }}>
                  No individual travelers assigned to this travel.
                </Typography>
              )}
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      <FlightCostModal
        open={showFlightCostModal}
        onClose={() => setShowFlightCostModal(false)}
        travelId={parseInt(id)}
        travelGroups={travelGroups}
        travelers={travelers}
        onSuccess={handleFlightCostSuccess}
      />
    </Box>
  );
}

export default TravelDetail;
