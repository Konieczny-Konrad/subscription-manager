import { useState, useEffect } from 'react';
import './App.css';

const API_URL = 'http://localhost:8080';

const INITIAL_FORM = {
  name: '',
  amount: '',
  currency: 'PLN',
  billingCycle: 'MONTHLY',
  nextPaymentDate: '',
  category: '',
  is_active: true
};

function App() {
  const [subscriptions, setSubscriptions] = useState([]);
  const [summary, setSummary] = useState(null);
  const [formData, setFormData] = useState(INITIAL_FORM);
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  async function fetchData() {
    try {
      const [subsRes, summaryRes] = await Promise.all([
        fetch(`${API_URL}/subscriptions`),
        fetch(`${API_URL}/summary`)
      ]);

      if (!subsRes.ok || !summaryRes.ok) {
        throw new Error('Błąd połączenia z serwerem');
      }

      const subsData = await subsRes.json();
      const summaryData = await summaryRes.json();

      setSubscriptions(subsData);
      setSummary(summaryData);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    fetchData();
  }, []);

  function handleChange(e) {
    const { name, value, type, checked } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value
    }));
  }

  // Wczytanie danych subskrypcji do formularza
  function handleEdit(sub) {
    setEditingId(sub.id);
    setFormData({
      name: sub.name,
      amount: sub.amount,
      currency: sub.currency || 'PLN',
      billingCycle: sub.billingCycle,
      nextPaymentDate: sub.nextPaymentDate,
      category: sub.category,
      is_active: sub.is_active
    });
  }

  function handleCancelEdit() {
    setEditingId(null);
    setFormData(INITIAL_FORM);
  }

  // Wysyłanie nowej (POST) lub edytowanej (PUT) subskrypcji
  async function handleSubmit(e) {
    e.preventDefault();

    const isEditing = editingId !== null;
    const url = isEditing
        ? `${API_URL}/subscriptions/${editingId}`
        : `${API_URL}/subscriptions`;

    try {
      const res = await fetch(url, {
        method: isEditing ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ...formData,
          amount: parseFloat(formData.amount)
        })
      });

      if (!res.ok) {
        const errorText = await res.text();
        throw new Error(errorText || 'Nie udało się zapisać subskrypcji');
      }

      setEditingId(null);
      setFormData(INITIAL_FORM);
      fetchData();
    } catch (err) {
      alert(err.message);
    }
  }

  async function handleDelete(id) {
    try {
      const res = await fetch(`${API_URL}/subscriptions/${id}`, {
        method: 'DELETE'
      });

      if (!res.ok) throw new Error('Nie udało się usunąć subskrypcji');

      if (editingId === id) {
        handleCancelEdit();
      }
      fetchData();
    } catch (err) {
      alert(err.message);
    }
  }

  if (loading) return <div className="container"><p>Ładowanie danych...</p></div>;
  if (error) return <div className="container"><p className="error">Błąd: {error}</p></div>;

  return (
      <div className="container">
        <h1>Menedżer Subskrypcji</h1>

        {summary && (
            <div className="summary-grid">
              <div className="card">
                <h3>Koszt miesięczny</h3>
                <p className="price">{summary.monthlyCost} PLN</p>
              </div>
              <div className="card">
                <h3>Koszt roczny</h3>
                <p className="price">{summary.yearlyCost} PLN</p>
              </div>
              <div className="card">
                <h3>Płatności w ciągu 7 dni</h3>
                <p className="price">{summary.upcomingPayments.length}</p>
              </div>
            </div>
        )}

        <form className="sub-form" onSubmit={handleSubmit}>
          <input
              name="name"
              placeholder="Nazwa (np. Disney+)"
              value={formData.name}
              onChange={handleChange}
              required
          />
          <input
              name="amount"
              type="number"
              step="0.01"
              placeholder="Kwota"
              value={formData.amount}
              onChange={handleChange}
              required
          />
          <select name="billingCycle" value={formData.billingCycle} onChange={handleChange}>
            <option value="MONTHLY">MONTHLY</option>
            <option value="YEARLY">YEARLY</option>
          </select>
          <input
              name="nextPaymentDate"
              type="date"
              value={formData.nextPaymentDate}
              onChange={handleChange}
              required
          />
          <input
              name="category"
              placeholder="Kategoria (np. Rozrywka)"
              value={formData.category}
              onChange={handleChange}
              required
          />
          <label style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
            <input
                name="is_active"
                type="checkbox"
                checked={formData.is_active}
                onChange={handleChange}
            />
            Aktywna
          </label>
          <button type="submit" className="btn-add">
            {editingId ? 'Zapisz zmiany' : 'Dodaj'}
          </button>
          {editingId && (
              <button type="button" onClick={handleCancelEdit}>
                Anuluj
              </button>
          )}
        </form>

        <table>
          <thead>
          <tr>
            <th>Nazwa</th>
            <th>Kwota</th>
            <th>Cykl</th>
            <th>Następna płatność</th>
            <th>Kategoria</th>
            <th>Status</th>
            <th>Akcje</th>
          </tr>
          </thead>
          <tbody>
          {subscriptions.map((sub) => (
              <tr key={sub.id}>
                <td><strong>{sub.name}</strong></td>
                <td>{sub.amount} {sub.currency}</td>
                <td>{sub.billingCycle}</td>
                <td>{sub.nextPaymentDate}</td>
                <td>{sub.category}</td>
                <td>{sub.is_active ? 'Aktywna' : 'Nieaktywna'}</td>
                <td style={{ display: 'flex', gap: '8px' }}>
                  <button onClick={() => handleEdit(sub)}>
                    Edytuj
                  </button>
                  <button className="btn-delete" onClick={() => handleDelete(sub.id)}>
                    Usuń
                  </button>
                </td>
              </tr>
          ))}
          </tbody>
        </table>
      </div>
  );
}

export default App;