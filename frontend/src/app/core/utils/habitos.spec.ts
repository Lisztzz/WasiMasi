import { HABITOS, HABITOS_EXCLUYENTES, enlaceWhatsapp, iconoHabito } from './habitos';

/** Validación TB4 - Hábitos del anfitrión y enlace de WhatsApp. */
describe('habitos', () => {
  it('arma el enlace de WhatsApp con el código de Perú y el saludo codificado', () => {
    expect(enlaceWhatsapp('987654321', 'Hola, ¿sigue disponible?'))
      .toBe('https://wa.me/51987654321?text=Hola%2C%20%C2%BFsigue%20disponible%3F');
  });

  it('cada par excluyente apunta a un hábito que existe', () => {
    const claves = HABITOS.map((h) => h.clave);
    for (const [a, b] of Object.entries(HABITOS_EXCLUYENTES)) {
      expect(claves).toContain(a);
      expect(HABITOS_EXCLUYENTES[b]).toBe(a);
    }
  });

  it('usa un ícono genérico para claves desconocidas', () => {
    expect(iconoHabito('no_fuma')).toBe('smoke_free');
    expect(iconoHabito('otra')).toBe('check');
  });
});
