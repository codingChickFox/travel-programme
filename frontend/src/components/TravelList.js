import React, { useState, useEffect } from 'react';
import { getTravels, createTravel, updateTravel, deleteTravel, getTravelGroups } from '../services/api';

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

  if (loading) return <div className="loading">Loading...</div>;

  return (
    <div className="container">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h1>Travels</h1>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>
          Add Travel
        </button>
      </div>

      {error && <div className="error">{error}</div>}

      {travels.length === 0 ? (
        <div className="empty-state">
          <p>No travels yet. Create your first travel!</p>
        </div>
      ) : (
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Destination</th>
              <th>Start Date</th>
              <th>End Date</th>
              <th>Group</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {travels.map((travel) => (
              <tr key={travel.id}>
                <td>{travel.id}</td>
                <td>{travel.name}</td>
                <td>{travel.destination}</td>
                <td>{travel.startDate}</td>
                <td>{travel.endDate}</td>
                <td>{getGroupName(travel.travelGroupId)}</td>
                <td className="actions">
                  <button className="btn btn-secondary" onClick={() => handleEdit(travel)}>
                    Edit
                  </button>
                  <button className="btn btn-danger" onClick={() => handleDelete(travel.id)}>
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
              <h2>{editingTravel ? 'Edit Travel' : 'Add Travel'}</h2>
              <button className="btn btn-secondary" onClick={handleCloseModal}>×</button>
            </div>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Name *</label>
                <input
                  type="text"
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Destination</label>
                <input
                  type="text"
                  value={formData.destination}
                  onChange={(e) => setFormData({ ...formData, destination: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>Start Date</label>
                <input
                  type="date"
                  value={formData.startDate}
                  onChange={(e) => setFormData({ ...formData, startDate: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>End Date</label>
                <input
                  type="date"
                  value={formData.endDate}
                  onChange={(e) => setFormData({ ...formData, endDate: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>Travel Group</label>
                <select
                  value={formData.travelGroupId}
                  onChange={(e) => setFormData({ ...formData, travelGroupId: e.target.value })}
                >
                  <option value="">Select a group (optional)</option>
                  {groups.map((group) => (
                    <option key={group.id} value={group.id}>
                      {group.name}
                    </option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label>Description</label>
                <textarea
                  value={formData.description}
                  onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                  rows="3"
                />
              </div>
              <div className="modal-actions">
                <button type="button" className="btn btn-secondary" onClick={handleCloseModal}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  {editingTravel ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default TravelList;
