import React, { useEffect, useState } from 'react';
import './App.css';

function App() {
  const [articles, setArticles] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch('/api/articles?page=1&limit=10')
      .then(response => response.json())
      .then(data => {
        setArticles(data.data.list);
        setLoading(false);
      })
      .catch(error => {
        console.error('Error fetching articles:', error);
        setLoading(false);
      });
  }, []);

  if (loading) {
    return <div className="loading">Loading...</div>;
  }

  return (
    <div className="app">
      <header className="header">
        <div className="container">
          <h1 className="title">🐱 猫咪博客</h1>
          <p className="subtitle">分享关于猫咪的一切</p>
        </div>
      </header>
      <main className="main">
        <div className="container">
          <div className="articles">
            {articles.map(article => (
              <div key={article.cid} className="article-card">
                <div className="article-header">
                  <h2 className="article-title">
                    <a href={`/detail/${article.cid}`}>{article.title}</a>
                  </h2>
                  <div className="article-meta">
                    <span className="meta-item">
                      <i className="fa fa-calendar-o"></i>
                      {new Date(article.created).toLocaleDateString()}
                    </span>
                    <span className="meta-item">
                      <i className="fa fa-folder-o"></i>
                      {article.categories}
                    </span>
                    <span className="meta-item">
                      <i className="fa fa-comment-o"></i>
                      {article.commentsNum} 评论
                    </span>
                    <span className="meta-item">
                      <i className="fa fa-eye"></i>
                      {article.hits} 阅读
                    </span>
                  </div>
                </div>
                <div className="article-excerpt">
                  {article.content.substring(0, 100)}...
                </div>
                <div className="article-readmore">
                  <a href={`/detail/${article.cid}`}>阅读全文 »</a>
                </div>
              </div>
            ))}
          </div>
        </div>
      </main>
      <footer className="footer">
        <div className="container">
          <p>© 2023 猫咪博客 | 基于 React + Spring Boot 开发</p>
        </div>
      </footer>
    </div>
  );
}

export default App;
