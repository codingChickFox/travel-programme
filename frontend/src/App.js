import React from 'react';
import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom';
import './App.css';
import TravelGroupList from './components/TravelGroupList';
import TravelList from './components/TravelList';
import TravelerList from './components/TravelerList';
import ExpenseList from './components/ExpenseList';
import Home from './components/Home';

function App() {
  return (
    <Router>
      <div className="App">
        <nav className="navbar">
          <div className="nav-brand">
            <Link to="/">Travel Manager</Link>
          </div>
          <ul className="nav-links">
            <li><Link to="/">Home</Link></li>
            <li><Link to="/travel-groups">Travel Groups</Link></li>
            <li><Link to="/travels">Travels</Link></li>
            <li><Link to="/travelers">Travelers</Link></li>
            <li><Link to="/expenses">Expenses</Link></li>
          </ul>
        </nav>

        <main className="main-content">
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/travel-groups" element={<TravelGroupList />} />
            <Route path="/travels" element={<TravelList />} />
            <Route path="/travelers" element={<TravelerList />} />
            <Route path="/expenses" element={<ExpenseList />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;
