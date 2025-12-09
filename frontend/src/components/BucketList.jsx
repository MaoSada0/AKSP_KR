import React, { useEffect, useState } from 'react';
import { bucketApi } from '../api';
import { useNavigate } from 'react-router-dom';

const BucketList = () => {
  const [buckets, setBuckets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    loadBuckets();
  }, []);

  const loadBuckets = async () => {
    try {
      const data = await bucketApi.getAllBuckets();
      setBuckets(data);
    } catch (err) {
      setError('Ошибка при загрузке бакетов');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <div className="loading">Загрузка...</div>;
  if (error) return <div className="error">{error}</div>;

  return (
    <div className="container">
      <h2>Все бакеты</h2>
      
      {buckets.length === 0 ? (
        <p>Нет доступных бакетов. Создайте первый!</p>
      ) : (
        <div className="bucket-list">
          {buckets.map((bucket) => (
            <div
              key={bucket.id}
              className="bucket-card"
              onClick={() => navigate(`/bucket/${bucket.id}`)}
            >
              <h3>{bucket.name}</h3>
              <p>{bucket.description}</p>
              <p><strong>Создал:</strong> {bucket.createdBy}</p>
              <p><strong>Файлов:</strong> {bucket.files?.length || 0}</p>
              <p><strong>Создан:</strong> {new Date(bucket.createdAt).toLocaleDateString('ru-RU')}</p>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default BucketList;


