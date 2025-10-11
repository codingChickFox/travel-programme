import React from 'react';

function Home() {
  return (
    <div className="container">
      <h1>Welcome to Travel Manager</h1>
      <div style={{ marginTop: '2rem' }}>
        <h2>About This Application</h2>
        <p style={{ lineHeight: '1.6', color: '#555' }}>
          Travel Manager is a comprehensive application designed to help you organize and track your travels.
        </p>
        
        <div style={{ marginTop: '2rem' }}>
          <h3>Features:</h3>
          <ul style={{ lineHeight: '2', color: '#555' }}>
            <li><strong>Travel Groups:</strong> Organize travels by groups (friends, family, etc.)</li>
            <li><strong>Travels:</strong> Create and manage travel plans with destinations and dates</li>
            <li><strong>Travelers:</strong> Track personal information including passport/ID details</li>
            <li><strong>Expenses:</strong> Manage travel expenses and split costs among travelers</li>
          </ul>
        </div>

        <div style={{ marginTop: '2rem' }}>
          <h3>Getting Started:</h3>
          <ol style={{ lineHeight: '2', color: '#555' }}>
            <li>Create a Travel Group for your friends or family</li>
            <li>Add a new Travel with destination and dates</li>
            <li>Add Travelers with their personal information</li>
            <li>Track Expenses and split costs fairly</li>
          </ol>
        </div>
      </div>
    </div>
  );
}

export default Home;
