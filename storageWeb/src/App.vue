<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
</script>

<template>
  <div class="app-shell">
    <nav class="nav">
      <RouterLink to="/ingredientes" class="nav-brand">StorageWeb</RouterLink>
      <div class="nav-links">
        <RouterLink to="/ingredientes">Ingredientes</RouterLink>
        <RouterLink to="/ingredientes/novo">Cadastrar</RouterLink>
        <RouterLink to="/ingredientes/retirada">Retirar</RouterLink>
        <RouterLink to="/volume">Volume</RouterLink>
        <RouterLink to="/compartimentos">Compartimentos</RouterLink>
        <RouterLink to="/historico">Histórico</RouterLink>
      </div>
    </nav>
    <main class="main">
      <RouterView />
    </main>
  </div>
</template>

<style>
*,
*::before,
*::after {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  background: #f5f5f5;
  color: #333;
  line-height: 1.6;
}

.app-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.nav {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  padding: 0.75rem 1.5rem;
  background: #1a1a2e;
  color: #fff;
  flex-wrap: wrap;
}

.nav-brand {
  font-weight: 700;
  font-size: 1.2rem;
  color: #e94560;
  text-decoration: none;
}

.nav-links {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.nav-links a {
  color: #ccc;
  text-decoration: none;
  font-size: 0.9rem;
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
  transition: background 0.2s, color 0.2s;
}

.nav-links a:hover,
.nav-links a.router-link-exact-active {
  background: #e94560;
  color: #fff;
}

.main {
  flex: 1;
  padding: 1.5rem;
  max-width: 960px;
  width: 100%;
  margin: 0 auto;
}

.view h2 {
  margin-bottom: 1rem;
  color: #1a1a2e;
}

.section {
  margin-bottom: 2rem;
}

.section h3 {
  margin-bottom: 0.75rem;
  color: #333;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  max-width: 400px;
  margin-bottom: 1rem;
}

.form-inline {
  flex-direction: row;
  flex-wrap: wrap;
  align-items: flex-end;
  max-width: 100%;
}

.form label {
  display: flex;
  flex-direction: column;
  font-size: 0.85rem;
  font-weight: 600;
  gap: 0.25rem;
}

.form input,
.form select {
  padding: 0.5rem;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 0.9rem;
}

.form input:focus,
.form select:focus {
  outline: none;
  border-color: #1a1a2e;
}

button,
.btn {
  padding: 0.5rem 1rem;
  background: #1a1a2e;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: background 0.2s;
}

button:hover,
.btn:hover {
  background: #16213e;
}

button:disabled,
.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.table {
  width: 100%;
  border-collapse: collapse;
  background: #fff;
  border-radius: 6px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.table th,
.table td {
  padding: 0.6rem 0.75rem;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.table th {
  background: #1a1a2e;
  color: #fff;
  font-size: 0.8rem;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.table tr:last-child td {
  border-bottom: none;
}

.card-grid {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.card {
  flex: 1;
  min-width: 180px;
  background: #fff;
  border-radius: 8px;
  padding: 1.5rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
}

.card-value {
  font-size: 2rem;
  font-weight: 700;
  color: #e94560;
}

.error {
  color: #d32f2f;
  background: #fce4ec;
  padding: 0.5rem 0.75rem;
  border-radius: 4px;
}

.success {
  color: #2e7d32;
  background: #e8f5e9;
  padding: 0.5rem 0.75rem;
  border-radius: 4px;
}

.tag-entrada {
  background: #e8f5e9;
  color: #2e7d32;
  padding: 0.15rem 0.5rem;
  border-radius: 4px;
  font-size: 0.8rem;
  font-weight: 600;
}

.tag-saida {
  background: #fce4ec;
  color: #d32f2f;
  padding: 0.15rem 0.5rem;
  border-radius: 4px;
  font-size: 0.8rem;
  font-weight: 600;
}
</style>
