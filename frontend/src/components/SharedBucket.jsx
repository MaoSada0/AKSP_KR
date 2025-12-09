import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { bucketApi } from '../api';

const SharedBucket = () => {
  const { shareLink } = useParams();
  const [bucket, setBucket] = useState(null);
  const [files, setFiles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (shareLink) {
      loadBucket();
    }
  }, [shareLink]);

  const loadBucket = async () => {
    try {
      const data = await bucketApi.getBucketByShareLink(shareLink);
      setBucket(data);
      setFiles(data.files || []);
    } catch (err) {
      setError('Бакет не найден или ссылка недействительна');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleDownload = async (fileId) => {
    try {
      const url = await bucketApi.getFileDownloadUrl(fileId);
      window.open(url, '_blank');
    } catch (err) {
      alert('Ошибка при получении ссылки на скачивание');
      console.error(err);
    }
  };

  const handleDelete = async (fileId, fileName) => {
    if (!window.confirm(`Вы уверены, что хотите удалить файл "${fileName}"?`)) {
      return;
    }

    try {
      await bucketApi.deleteFile(fileId);
      loadBucket(); // Reload bucket data
      alert('Файл успешно удален!');
    } catch (err) {
      alert('Ошибка при удалении файла');
      console.error(err);
    }
  };

  const formatFileSize = (bytes) => {
    if (bytes < 1024) return bytes + ' Б';
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' КБ';
    return (bytes / (1024 * 1024)).toFixed(2) + ' МБ';
  };

  if (loading) return <div className="loading">Загрузка...</div>;
  if (error) return <div className="error">{error}</div>;
  if (!bucket) return <div className="error">Бакет не найден</div>;

  return (
    <div className="container">
      <h2>{bucket.name}</h2>
      
      <div className="bucket-info">
        <p><strong>Описание:</strong> {bucket.description}</p>
        <p><strong>Создал:</strong> {bucket.createdBy}</p>
        <p><strong>Создан:</strong> {new Date(bucket.createdAt).toLocaleDateString('ru-RU')}</p>
      </div>

      <div className="file-list">
        <h3>Доступные файлы ({files.length})</h3>
        {files.length === 0 ? (
          <p>Нет доступных файлов</p>
        ) : (
          files.map((file) => (
            <div key={file.id} className="file-item">
              <div className="file-info">
                <h4>{file.fileName}</h4>
                <p>
                  Размер: {formatFileSize(file.fileSize)} | 
                  Загрузил: {file.uploadedBy} | 
                  Дата: {new Date(file.uploadedAt).toLocaleDateString('ru-RU')}
                </p>
              </div>
              <button className="btn" onClick={() => handleDownload(file.id)}>
                Скачать
              </button>
            </div>
          ))
        )}
      </div>
    </div>
  );
};

export default SharedBucket;

