import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { bucketApi } from '../api';

const BucketDetails = () => {
  const { id } = useParams();
  const [bucket, setBucket] = useState(null);
  const [files, setFiles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [uploadedBy, setUploadedBy] = useState('');
  const [selectedFile, setSelectedFile] = useState(null);
  const [uploading, setUploading] = useState(false);

  useEffect(() => {
    if (id) {
      loadBucket();
      loadFiles();
    }
  }, [id]);

  const loadBucket = async () => {
    try {
      const data = await bucketApi.getBucketById(id);
      setBucket(data);
    } catch (err) {
      setError('Ошибка при загрузке бакета');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const loadFiles = async () => {
    try {
      const data = await bucketApi.getFilesInBucket(id);
      setFiles(data);
    } catch (err) {
      console.error('Ошибка при загрузке файлов', err);
    }
  };

  const handleFileUpload = async (e) => {
    e.preventDefault();
    if (!selectedFile || !uploadedBy || !id) return;

    setUploading(true);
    try {
      await bucketApi.uploadFile(id, selectedFile, uploadedBy);
      setSelectedFile(null);
      setUploadedBy('');
      loadFiles();
      alert('Файл успешно загружен!');
    } catch (err) {
      alert('Ошибка при загрузке файла');
      console.error(err);
    } finally {
      setUploading(false);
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
      loadFiles(); // Reload file list
      alert('Файл успешно удален!');
    } catch (err) {
      alert('Ошибка при удалении файла');
      console.error(err);
    }
  };

  const copyShareLink = () => {
    const url = `${window.location.origin}/share/${bucket?.shareLink}`;
    navigator.clipboard.writeText(url);
    alert('Ссылка скопирована в буфер обмена!');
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
        
        <div className="share-link">
          <input
            type="text"
            value={`${window.location.origin}/share/${bucket.shareLink}`}
            readOnly
          />
          <button className="btn" onClick={copyShareLink}>
            Копировать ссылку
          </button>
        </div>
      </div>

      <div className="file-upload">
        <h3>Загрузить файл</h3>
        <form onSubmit={handleFileUpload}>
          <div className="form-group">
            <label htmlFor="file">Выберите файл</label>
            <input
              id="file"
              type="file"
              onChange={(e) => setSelectedFile(e.target.files?.[0] || null)}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="uploadedBy">Ваше имя</label>
            <input
              id="uploadedBy"
              type="text"
              value={uploadedBy}
              onChange={(e) => setUploadedBy(e.target.value)}
              required
              placeholder="Иван Иванов"
            />
          </div>

          <button type="submit" className="btn" disabled={uploading}>
            {uploading ? 'Загрузка...' : 'Загрузить файл'}
          </button>
        </form>
      </div>

      <div className="file-list">
        <h3>Файлы ({files.length})</h3>
        {files.length === 0 ? (
          <p>Нет загруженных файлов</p>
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
              <div style={{ display: 'flex', gap: '10px' }}>
                <button className="btn" onClick={() => handleDownload(file.id)}>
                  Скачать
                </button>
                <button 
                  className="btn" 
                  style={{ background: 'linear-gradient(135deg, #f44336 0%, #e91e63 100%)' }}
                  onClick={() => handleDelete(file.id, file.fileName)}
                >
                  Удалить
                </button>
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
};

export default BucketDetails;

