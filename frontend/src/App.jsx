import { useState, useEffect, useCallback } from 'react'
import { taskApi } from './api/taskApi'
import './index.css'

const STATUS_COLS = [
  { key: 'TODO',        label: 'À faire',     accent: '#6366f1' },
  { key: 'IN_PROGRESS', label: 'En cours',    accent: '#f59e0b' },
  { key: 'DONE',        label: 'Terminé',     accent: '#10b981' },
]

const PRIORITY_META = {
  HIGH:   { label: 'Haute',   color: '#ef4444' },
  MEDIUM: { label: 'Moyenne', color: '#f59e0b' },
  LOW:    { label: 'Basse',   color: '#6b7280' },
}

function PriorityDot({ priority }) {
  const meta = PRIORITY_META[priority] || PRIORITY_META.LOW
  return (
    <span style={{
      display: 'inline-block', width: 8, height: 8,
      borderRadius: '50%', background: meta.color,
      marginRight: 6, flexShrink: 0,
    }} title={meta.label} />
  )
}

function TaskCard({ task, onStart, onComplete, onDelete }) {
  const [hovering, setHovering] = useState(false)
  return (
    <div
      className="task-card"
      style={{ '--accent': STATUS_COLS.find(c => c.key === task.status)?.accent }}
      onMouseEnter={() => setHovering(true)}
      onMouseLeave={() => setHovering(false)}
    >
      <div className="task-card-header">
        <div style={{ display: 'flex', alignItems: 'center', flex: 1, minWidth: 0 }}>
          <PriorityDot priority={task.priority} />
          <span className="task-title">{task.title}</span>
        </div>
        {hovering && (
          <button className="btn-icon danger" onClick={() => onDelete(task.id)} title="Supprimer">
            ×
          </button>
        )}
      </div>
      {task.description && (
        <p className="task-desc">{task.description}</p>
      )}
      <div className="task-card-footer">
        <span className="task-date">
          {new Date(task.createdAt).toLocaleDateString('fr-FR', { day: '2-digit', month: 'short' })}
        </span>
        <div style={{ display: 'flex', gap: 6 }}>
          {task.status === 'TODO' && (
            <button className="btn-action" style={{ '--btn-color': '#6366f1' }} onClick={() => onStart(task.id)}>
              Démarrer
            </button>
          )}
          {task.status === 'IN_PROGRESS' && (
            <button className="btn-action" style={{ '--btn-color': '#10b981' }} onClick={() => onComplete(task.id)}>
              Terminer
            </button>
          )}
        </div>
      </div>
    </div>
  )
}

function CreateModal({ onClose, onCreate }) {
  const [form, setForm] = useState({ title: '', description: '', priority: 'MEDIUM' })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!form.title.trim()) { setError('Le titre est obligatoire'); return }
    setLoading(true)
    try {
      await onCreate(form)
      onClose()
    } catch {
      setError('Erreur lors de la création')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={e => e.stopPropagation()}>
        <div className="modal-header">
          <h2>Nouvelle tâche</h2>
          <button className="btn-icon" onClick={onClose}>×</button>
        </div>
        <form onSubmit={handleSubmit}>
          <div className="field">
            <label>Titre *</label>
            <input
              autoFocus
              value={form.title}
              onChange={e => setForm(f => ({ ...f, title: e.target.value }))}
              placeholder="Ex : Dockeriser l'application"
            />
          </div>
          <div className="field">
            <label>Description</label>
            <textarea
              value={form.description}
              onChange={e => setForm(f => ({ ...f, description: e.target.value }))}
              placeholder="Détails optionnels..."
              rows={3}
            />
          </div>
          <div className="field">
            <label>Priorité</label>
            <div className="priority-group">
              {Object.entries(PRIORITY_META).map(([key, meta]) => (
                <label key={key} className={`priority-option ${form.priority === key ? 'selected' : ''}`}
                  style={{ '--p-color': meta.color }}>
                  <input type="radio" name="priority" value={key}
                    checked={form.priority === key}
                    onChange={() => setForm(f => ({ ...f, priority: key }))} />
                  <PriorityDot priority={key} />
                  {meta.label}
                </label>
              ))}
            </div>
          </div>
          {error && <p className="error-msg">{error}</p>}
          <div className="modal-footer">
            <button type="button" className="btn-secondary" onClick={onClose}>Annuler</button>
            <button type="submit" className="btn-primary" disabled={loading}>
              {loading ? 'Création...' : 'Créer la tâche'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default function App() {
  const [tasks, setTasks]       = useState([])
  const [loading, setLoading]   = useState(true)
  const [error, setError]       = useState(null)
  const [showModal, setShowModal] = useState(false)

  const load = useCallback(async () => {
    try {
      setError(null)
      const data = await taskApi.getAll()
      setTasks(data)
    } catch {
      setError('Impossible de charger les tâches — le backend est-il démarré ?')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => { load() }, [load])

  const handleCreate   = async (data)  => { await taskApi.create(data);     load() }
  const handleStart    = async (id)    => { await taskApi.start(id);        load() }
  const handleComplete = async (id)    => { await taskApi.complete(id);     load() }
  const handleDelete   = async (id)    => { await taskApi.delete(id);       load() }

  const tasksByStatus = (status) => tasks.filter(t => t.status === status)

  const stats = {
    total:      tasks.length,
    todo:       tasksByStatus('TODO').length,
    inProgress: tasksByStatus('IN_PROGRESS').length,
    done:       tasksByStatus('DONE').length,
  }

  return (
    <div className="app">
      <header className="header">
        <div className="header-inner">
          <div>
            <div className="logo">
              <span className="logo-mark" />
              DevOps Lab
            </div>
            <p className="header-sub">Ton projet fil rouge pour apprendre le DevOps</p>
          </div>
          <div className="stats">
            <div className="stat"><span className="stat-n">{stats.total}</span><span>total</span></div>
            <div className="stat"><span className="stat-n" style={{color:'#6366f1'}}>{stats.todo}</span><span>à faire</span></div>
            <div className="stat"><span className="stat-n" style={{color:'#f59e0b'}}>{stats.inProgress}</span><span>en cours</span></div>
            <div className="stat"><span className="stat-n" style={{color:'#10b981'}}>{stats.done}</span><span>terminés</span></div>
          </div>
          <button className="btn-primary" onClick={() => setShowModal(true)}>
            + Nouvelle tâche
          </button>
        </div>
      </header>

      <main className="main">
        {loading && (
          <div className="centered">
            <div className="spinner" />
            <p style={{color:'#6b7280',marginTop:12}}>Connexion au backend...</p>
          </div>
        )}

        {error && (
          <div className="error-banner">
            <strong>Erreur de connexion</strong>
            <p>{error}</p>
            <button className="btn-secondary" onClick={load}>Réessayer</button>
          </div>
        )}

        {!loading && !error && (
          <div className="board">
            {STATUS_COLS.map(col => (
              <div key={col.key} className="column">
                <div className="column-header" style={{ '--col-accent': col.accent }}>
                  <span className="col-dot" />
                  <span className="col-label">{col.label}</span>
                  <span className="col-count">{tasksByStatus(col.key).length}</span>
                </div>
                <div className="column-body">
                  {tasksByStatus(col.key).length === 0 ? (
                    <div className="empty-col">Aucune tâche</div>
                  ) : (
                    tasksByStatus(col.key).map(task => (
                      <TaskCard
                        key={task.id}
                        task={task}
                        onStart={handleStart}
                        onComplete={handleComplete}
                        onDelete={handleDelete}
                      />
                    ))
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </main>

      {showModal && (
        <CreateModal onClose={() => setShowModal(false)} onCreate={handleCreate} />
      )}
    </div>
  )
}
