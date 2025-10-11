import React, { useState, useEffect } from 'react';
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

  if (loading) return <div className="loading">Loading...</div>;

  return (
    <div className="container">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h1>Travelers</h1>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>
          Add Traveler
        </button>
      </div>

      {error && <div className="error">{error}</div>}

      {travelers.length === 0 ? (
        <div className="empty-state">
          <p>No travelers yet. Add your first traveler!</p>
        </div>
      ) : (
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Email</th>
              <th>Phone</th>
              <th>Travel</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {travelers.map((traveler) => (
              <tr key={traveler.id}>
                <td>{traveler.id}</td>
                <td>{traveler.firstName} {traveler.lastName}</td>
                <td>{traveler.email}</td>
                <td>{traveler.phone || 'N/A'}</td>
                <td>{getTravelName(traveler.travelId)}</td>
                <td className="actions">
                  <button className="btn btn-secondary" onClick={() => handleEdit(traveler)}>
                    Edit
                  </button>
                  <button className="btn btn-danger" onClick={() => handleDelete(traveler.id)}>
                    Delete
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {showModal && (
        <div className="modal-overlay" onClick={handleCloseModal}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>{editingTraveler ? 'Edit Traveler' : 'Add Traveler'}</h2>
              <button className="btn btn-secondary" onClick={handleCloseModal}>×</button>
            </div>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>First Name *</label>
                <input
                  type="text"
                  value={formData.firstName}
                  onChange={(e) => setFormData({ ...formData, firstName: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Last Name *</label>
                <input
                  type="text"
                  value={formData.lastName}
                  onChange={(e) => setFormData({ ...formData, lastName: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Email *</label>
                <input
                  type="email"
                  value={formData.email}
                  onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Phone</label>
                <input
                  type="tel"
                  value={formData.phone}
                  onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>Date of Birth</label>
                <input
                  type="date"
                  value={formData.dateOfBirth}
                  onChange={(e) => setFormData({ ...formData, dateOfBirth: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>Passport Number</label>
                <input
                  type="text"
                  value={formData.passportNumber}
                  onChange={(e) => setFormData({ ...formData, passportNumber: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>Passport Expiry</label>
                <input
                  type="date"
                  value={formData.passportExpiry}
                  onChange={(e) => setFormData({ ...formData, passportExpiry: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>ID Card Number</label>
                <input
                  type="text"
                  value={formData.idCardNumber}
                  onChange={(e) => setFormData({ ...formData, idCardNumber: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>ID Card Expiry</label>
                <input
                  type="date"
                  value={formData.idCardExpiry}
                  onChange={(e) => setFormData({ ...formData, idCardExpiry: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>Travel *</label>
                <select
                  value={formData.travelId}
                  onChange={(e) => setFormData({ ...formData, travelId: e.target.value })}
                  required
                >
                  <option value="">Select a travel</option>
                  {travels.map((travel) => (
                    <option key={travel.id} value={travel.id}>
                      {travel.name}
                    </option>
                  ))}
                </select>
              </div>
              <div className="modal-actions">
                <button type="button" className="btn btn-secondary" onClick={handleCloseModal}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  {editingTraveler ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default TravelerList;
