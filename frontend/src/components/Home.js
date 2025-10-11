import React from 'react';
import {
  Typography,
  Paper,
  Box,
  List,
  ListItem,
  ListItemIcon,
  ListItemText,
  Card,
  CardContent,
  Grid,
} from '@mui/material';
import GroupIcon from '@mui/icons-material/Group';
import FlightIcon from '@mui/icons-material/Flight';
import PersonIcon from '@mui/icons-material/Person';
import ReceiptIcon from '@mui/icons-material/Receipt';

function Home() {
  const features = [
    {
      title: 'Travel Groups',
      description: 'Organize travels by groups (friends, family, etc.)',
      icon: <GroupIcon color="primary" fontSize="large" />,
    },
    {
      title: 'Travels',
      description: 'Create and manage travel plans with destinations and dates',
      icon: <FlightIcon color="primary" fontSize="large" />,
    },
    {
      title: 'Travelers',
      description: 'Track personal information including passport/ID details',
      icon: <PersonIcon color="primary" fontSize="large" />,
    },
    {
      title: 'Expenses',
      description: 'Manage travel expenses and split costs among travelers',
      icon: <ReceiptIcon color="primary" fontSize="large" />,
    },
  ];

  const steps = [
    'Create a Travel Group for your friends or family',
    'Add a new Travel with destination and dates',
    'Add Travelers with their personal information',
    'Track Expenses and split costs fairly',
  ];

  return (
    <Box>
      <Typography variant="h4" component="h1" gutterBottom>
        Welcome to Travel Manager
      </Typography>

      <Paper elevation={2} sx={{ p: 3, mb: 3 }}>
        <Typography variant="h6" gutterBottom>
          About This Application
        </Typography>
        <Typography variant="body1" color="text.secondary" paragraph>
          Travel Manager is a comprehensive application designed to help you organize and track your travels.
        </Typography>
      </Paper>

      <Typography variant="h6" gutterBottom>
        Features
      </Typography>
      <Grid container spacing={2} sx={{ mb: 3 }}>
        {features.map((feature, index) => (
          <Grid item xs={12} sm={6} md={3} key={index}>
            <Card elevation={2} sx={{ height: '100%' }}>
              <CardContent sx={{ textAlign: 'center' }}>
                <Box sx={{ mb: 2 }}>{feature.icon}</Box>
                <Typography variant="h6" gutterBottom>
                  {feature.title}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  {feature.description}
                </Typography>
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>

      <Paper elevation={2} sx={{ p: 3 }}>
        <Typography variant="h6" gutterBottom>
          Getting Started
        </Typography>
        <List>
          {steps.map((step, index) => (
            <ListItem key={index}>
              <ListItemIcon>
                <Typography variant="h6" color="primary">
                  {index + 1}.
                </Typography>
              </ListItemIcon>
              <ListItemText primary={step} />
            </ListItem>
          ))}
        </List>
      </Paper>
    </Box>
  );
}

export default Home;
