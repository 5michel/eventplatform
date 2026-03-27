/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/reactjs.jsx to edit this template
 */
const video   = document.getElementById('video');
const canvas  = document.getElementById('canvas');
const ctx     = canvas.getContext('2d');
const resultat= document.getElementById('resultat');

// Démarrer la webcam
navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } })
  .then(stream => { video.srcObject = stream; video.play(); scanFrame(); });

function scanFrame() {
  if (video.readyState === video.HAVE_ENOUGH_DATA) {
    canvas.width  = video.videoWidth;
    canvas.height = video.videoHeight;
    ctx.drawImage(video, 0, 0);

    // jsQR analyse chaque frame de la webcam
    const imageData = ctx.getImageData(0, 0, canvas.width, canvas.height);
    const code = jsQR(imageData.data, imageData.width, imageData.height);

    if (code) {
      // QR détecté : appel API REST JAX-RS
      validerBilletAPI(code.data);
      return;  // Arrêter le scan après détection
    }
  }
  requestAnimationFrame(scanFrame);  // Continuer le scan
}

async function validerBilletAPI(qrContent) {
  const eventId = document.getElementById('eventId').value;

  const resp = await fetch('/eventplatform/api/tickets/valider', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ qrContent, eventId: parseInt(eventId) })
  });

  const data = await resp.json();

  if (resp.ok) {
    // HTTP 200 — Billet valide
    resultat.className = 'alert alert-success';
    resultat.innerHTML = `VALIDE — ${data.nomTitulaire}`;
  } else {
    // HTTP 409 — déjà utilisé | HTTP 400 — QR invalide
    resultat.className = 'alert alert-danger';
    resultat.innerHTML = `REFUS — ${data.message}`;
  }
}

