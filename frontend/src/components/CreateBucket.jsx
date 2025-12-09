import React, { useState } from 'react';
import { bucketApi } from '../api';
import { useNavigate } from 'react-router-dom';

const CreateBucket = () => {
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [createdBy, setCreatedBy] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const request = {
        name,
        description,
        createdBy,
      };

      const bucket = await bucketApi.createBucket(request);
      navigate(`/bucket/${bucket.id}`);
    } catch (err) {
      setError('Ошибка при создании бакета. Попробуйте снова.');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container">
      <h2>Создать новый бакет</h2>
      {error && <div className="error">{error}</div>}
      
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label htmlFor="name">Название бакета *</label>
          <input
            id="name"
            type="text"
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
            placeholder="Например: Материалы по математике"
          />
        </div>

        <div className="form-group">
          <label htmlFor="description">Описание</label>
          <textarea
            id="description"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder="Краткое описание содержимого бакета"
          />
        </div>

        <div className="form-group">
          <label htmlFor="createdBy">Ваше имя *</label>
          <input
            id="createdBy"
            type="text"
            value={createdBy}
            onChange={(e) => setCreatedBy(e.target.value)}
            required
            placeholder="Иван Иванов"
          />
        </div>

        <button type="submit" className="btn" disabled={loading}>
          {loading ? 'Создание...' : 'Создать бакет'}
        </button>
      </form>
    </div>
  );
};

export default CreateBucket;


