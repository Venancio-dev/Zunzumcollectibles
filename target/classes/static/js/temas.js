// script.js
const toggleButton = document.getElementById('toggleTheme');
const icon = toggleButton.querySelector('i');

toggleButton.addEventListener('click', () => {
  document.body.classList.toggle('dark-mode');

  // Alterna ícone
  if(document.body.classList.contains('dark-mode')){
    icon.classList.replace('bi-sun-fill', 'bi-moon-fill');
    localStorage.setItem('theme', 'dark');
  } else {
    icon.classList.replace('bi-moon-fill', 'bi-sun-fill');
    localStorage.setItem('theme', 'light');
  }
});

// Carregar preferência salva
window.addEventListener('load', () => {
  const savedTheme = localStorage.getItem('theme');
  if(savedTheme === 'dark'){
    document.body.classList.add('dark-mode');
    icon.classList.replace('bi-sun-fill', 'bi-moon-fill');
  }
});