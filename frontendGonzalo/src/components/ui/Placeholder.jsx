// Página temporal para las secciones aún no implementadas (nav sin 404).
export default function Placeholder({ title, icon = 'construction' }) {
  return (
    <div>
      <h2 className="font-headline text-3xl text-on-background mb-1">{title}</h2>
      <p className="font-body text-on-surface-variant mb-10">Sección en construcción.</p>
      <div className="glass-card rounded-2xl p-16 flex flex-col items-center justify-center gap-3 text-outline">
        <span className="material-symbols-outlined text-5xl">{icon}</span>
        <p className="font-body">Próximamente conectamos esta pantalla al backend.</p>
      </div>
    </div>
  )
}
