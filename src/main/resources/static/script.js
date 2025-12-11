document.addEventListener('DOMContentLoaded', () => {
  const form = document.getElementById('contactForm');
  const modalEl = document.getElementById('confirmModal');
  const modalMessage = document.getElementById('modalMessage');

  if (form && modalEl) {


      const modalInstance = new bootstrap.Modal(modalEl);

      form.addEventListener('submit', (e) => {
        if (!form.checkValidity()) {
          e.preventDefault();
          e.stopPropagation();
        } else {
          e.preventDefault();

          const nombreInput = document.getElementById('nombre');
          const nombre = nombreInput ? nombreInput.value.trim() : '';

          if (modalMessage) {
              modalMessage.textContent = nombre
                ? `Gracias, ${nombre}. Hemos recibido tu mensaje. ¡Te contactaremos pronto!`
                : '¡Gracias! Hemos recibido tu mensaje.';
          }

          modalInstance.show();

          form.reset();
          form.classList.remove('was-validated');
        }
        form.classList.add('was-validated');
      });
  }
});