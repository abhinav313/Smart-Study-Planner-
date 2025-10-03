import { useState, useEffect } from 'react';

interface StudyGoal {
  id: string;
  title: string;
  description: string;
  deadline: string;
  priority: 'low' | 'medium' | 'high';
  completed: boolean;
  createdAt: string;
}

const SmartStudyPlanner = () => {
  const [goals, setGoals] = useState<StudyGoal[]>([]);
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [deadline, setDeadline] = useState('');
  const [priority, setPriority] = useState<'low' | 'medium' | 'high'>('medium');
  const [filter, setFilter] = useState<'all' | 'active' | 'completed'>('all');
  const [view, setView] = useState<'list' | 'timeline'>('list');
  const [editingId, setEditingId] = useState<string | null>(null);

  // Load goals from localStorage on component mount
  useEffect(() => {
    const savedGoals = localStorage.getItem('studyGoals');
    if (savedGoals) {
      setGoals(JSON.parse(savedGoals));
    }
  }, []);

  // Save goals to localStorage whenever they change
  useEffect(() => {
    localStorage.setItem('studyGoals', JSON.stringify(goals));
  }, [goals]);

  const generateId = () => {
    return Date.now().toString(36) + Math.random().toString(36).substring(2);
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!title.trim()) return;
    
    if (editingId) {
      // Update existing goal
      setGoals(goals.map(goal => 
        goal.id === editingId 
          ? { ...goal, title, description, deadline, priority }
          : goal
      ));
      setEditingId(null);
    } else {
      // Add new goal
      const newGoal: StudyGoal = {
        id: generateId(),
        title,
        description,
        deadline,
        priority,
        completed: false,
        createdAt: new Date().toISOString()
      };
      setGoals([...goals, newGoal]);
    }
    
    // Reset form
    setTitle('');
    setDescription('');
    setDeadline('');
    setPriority('medium');
  };

  const toggleComplete = (id: string) => {
    setGoals(goals.map(goal => 
      goal.id === id 
        ? { ...goal, completed: !goal.completed }
        : goal
    ));
  };

  const deleteGoal = (id: string) => {
    setGoals(goals.filter(goal => goal.id !== id));
    if (editingId === id) {
      setEditingId(null);
      setTitle('');
      setDescription('');
      setDeadline('');
      setPriority('medium');
    }
  };

  const startEditing = (goal: StudyGoal) => {
    setEditingId(goal.id);
    setTitle(goal.title);
    setDescription(goal.description);
    setDeadline(goal.deadline);
    setPriority(goal.priority);
  };

  const cancelEditing = () => {
    setEditingId(null);
    setTitle('');
    setDescription('');
    setDeadline('');
    setPriority('medium');
  };

  const filteredGoals = goals.filter(goal => {
    if (filter === 'active') return !goal.completed;
    if (filter === 'completed') return goal.completed;
    return true;
  });

  const priorityColors = {
    low: 'bg-green-100 text-green-800 border-green-200',
    medium: 'bg-yellow-100 text-yellow-800 border-yellow-200',
    high: 'bg-red-100 text-red-800 border-red-200'
  };

  return (
    <div className="min-h-screen bg-background p-4 md:p-6 lg:p-8">
      <div className="max-w-6xl mx-auto">
        <header className="text-center mb-8">
          <h1 className="text-3xl font-bold text-foreground mb-2">Smart Study Planner</h1>
          <p className="text-muted-foreground">Organize your academic tasks and boost productivity</p>
        </header>

        {/* Create/Edit Goal Form */}
        <div className="bg-card rounded-lg shadow-sm p-6 mb-8 border border-border">
          <h2 className="text-xl font-semibold text-foreground mb-4">
            {editingId ? 'Edit Study Goal' : 'Create New Study Goal'}
          </h2>
          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label htmlFor="title" className="block text-sm font-medium text-foreground mb-1">
                Title *
              </label>
              <input
                type="text"
                id="title"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                className="w-full px-3 py-2 border border-border rounded-md focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent"
                placeholder="e.g., Complete Calculus homework"
                required
              />
            </div>

            <div>
              <label htmlFor="description" className="block text-sm font-medium text-foreground mb-1">
                Description
              </label>
              <textarea
                id="description"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                rows={3}
                className="w-full px-3 py-2 border border-border rounded-md focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent"
                placeholder="Details about what you need to study..."
              />
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label htmlFor="deadline" className="block text-sm font-medium text-foreground mb-1">
                  Deadline
                </label>
                <input
                  type="date"
                  id="deadline"
                  value={deadline}
                  onChange={(e) => setDeadline(e.target.value)}
                  className="w-full px-3 py-2 border border-border rounded-md focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent"
                />
              </div>

              <div>
                <label htmlFor="priority" className="block text-sm font-medium text-foreground mb-1">
                  Priority
                </label>
                <select
                  id="priority"
                  value={priority}
                  onChange={(e) => setPriority(e.target.value as 'low' | 'medium' | 'high')}
                  className="w-full px-3 py-2 border border-border rounded-md focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent"
                >
                  <option value="low">Low</option>
                  <option value="medium">Medium</option>
                  <option value="high">High</option>
                </select>
              </div>
            </div>

            <div className="flex gap-2">
              <button
                type="submit"
                className="px-4 py-2 bg-primary text-primary-foreground rounded-md hover:bg-primary/90 transition-colors"
              >
                {editingId ? 'Update Goal' : 'Add Goal'}
              </button>
              {editingId && (
                <button
                  type="button"
                  onClick={cancelEditing}
                  className="px-4 py-2 bg-muted text-muted-foreground rounded-md hover:bg-muted/80 transition-colors"
                >
                  Cancel
                </button>
              )}
            </div>
          </form>
        </div>

        {/* Controls */}
        <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-6">
          <div className="flex gap-2">
            <button
              onClick={() => setFilter('all')}
              className={`px-3 py-1 rounded-md text-sm ${
                filter === 'all' 
                  ? 'bg-primary text-primary-foreground' 
                  : 'bg-muted text-muted-foreground hover:bg-muted/80'
              }`}
            >
              All
            </button>
            <button
              onClick={() => setFilter('active')}
              className={`px-3 py-1 rounded-md text-sm ${
                filter === 'active' 
                  ? 'bg-primary text-primary-foreground' 
                  : 'bg-muted text-muted-foreground hover:bg-muted/80'
              }`}
            >
              Active
            </button>
            <button
              onClick={() => setFilter('completed')}
              className={`px-3 py-1 rounded-md text-sm ${
                filter === 'completed' 
                  ? 'bg-primary text-primary-foreground' 
                  : 'bg-muted text-muted-foreground hover:bg-muted/80'
              }`}
            >
              Completed
            </button>
          </div>

          <div className="flex gap-2">
            <button
              onClick={() => setView('list')}
              className={`px-3 py-1 rounded-md text-sm ${
                view === 'list' 
                  ? 'bg-primary text-primary-foreground' 
                  : 'bg-muted text-muted-foreground hover:bg-muted/80'
              }`}
            >
              List View
            </button>
            <button
              onClick={() => setView('timeline')}
              className={`px-3 py-1 rounded-md text-sm ${
                view === 'timeline' 
                  ? 'bg-primary text-primary-foreground' 
                  : 'bg-muted text-muted-foreground hover:bg-muted/80'
              }`}
            >
              Timeline
            </button>
          </div>
        </div>

        {/* Goals Display */}
        {view === 'list' ? (
          <div className="space-y-4">
            {filteredGoals.length === 0 ? (
              <div className="text-center py-12 bg-card rounded-lg border border-border">
                <p className="text-muted-foreground">No study goals found. Create your first goal!</p>
              </div>
            ) : (
              filteredGoals.map((goal) => (
                <div key={goal.id} className="bg-card rounded-lg shadow-sm p-4 border border-border">
                  <div className="flex items-start justify-between mb-3">
                    <div className="flex items-center gap-3">
                      <input
                        type="checkbox"
                        checked={goal.completed}
                        onChange={() => toggleComplete(goal.id)}
                        className="h-5 w-5 rounded border-border text-primary focus:ring-primary"
                      />
                      <div>
                        <h3 className={`font-medium ${goal.completed ? 'line-through text-muted-foreground' : 'text-foreground'}`}>
                          {goal.title}
                        </h3>
                        {goal.description && (
                          <p className="text-sm text-muted-foreground mt-1">{goal.description}</p>
                        )}
                      </div>
                    </div>
                    <span className={`px-2 py-1 text-xs rounded-full border ${priorityColors[goal.priority]}`}>
                      {goal.priority}
                    </span>
                  </div>
                  
                  <div className="flex items-center justify-between text-sm text-muted-foreground">
                    {goal.deadline && (
                      <span>Due: {new Date(goal.deadline).toLocaleDateString()}</span>
                    )}
                    <div className="flex gap-2">
                      <button
                        onClick={() => startEditing(goal)}
                        className="text-primary hover:text-primary/80 transition-colors"
                      >
                        Edit
                      </button>
                      <button
                        onClick={() => deleteGoal(goal.id)}
                        className="text-destructive hover:text-destructive/80 transition-colors"
                      >
                        Delete
                      </button>
                    </div>
                  </div>
                </div>
              ))
            )}
          </div>
        ) : (
          <div className="bg-card rounded-lg p-6 border border-border">
            <h2 className="text-xl font-semibold text-foreground mb-4">Study Timeline</h2>
            {filteredGoals.length === 0 ? (
              <p className="text-muted-foreground text-center py-8">No study goals to display on timeline</p>
            ) : (
              <div className="space-y-3">
                {filteredGoals
                  .filter(goal => goal.deadline)
                  .sort((a, b) => new Date(a.deadline).getTime() - new Date(b.deadline).getTime())
                  .map(goal => (
                    <div key={goal.id} className="flex items-center gap-4 p-3 bg-muted/30 rounded-lg">
                      <div className={`w-3 h-3 rounded-full ${goal.completed ? 'bg-green-500' : 'bg-primary'}`}></div>
                      <div className="flex-1">
                        <p className={`font-medium ${goal.completed ? 'line-through text-muted-foreground' : 'text-foreground'}`}>
                          {goal.title}
                        </p>
                        <p className="text-sm text-muted-foreground">
                          Due: {new Date(goal.deadline).toLocaleDateString()}
                        </p>
                      </div>
                      <span className={`px-2 py-1 text-xs rounded-full border ${priorityColors[goal.priority]}`}>
                        {goal.priority}
                      </span>
                    </div>
                  ))
                }
                {filteredGoals.filter(goal => !goal.deadline).length > 0 && (
                  <div className="mt-6">
                    <h3 className="font-medium text-foreground mb-2">Goals without deadlines:</h3>
                    {filteredGoals
                      .filter(goal => !goal.deadline)
                      .map(goal => (
                        <div key={goal.id} className="flex items-center gap-4 p-3 bg-muted/30 rounded-lg mb-2">
                          <div className={`w-3 h-3 rounded-full ${goal.completed ? 'bg-green-500' : 'bg-primary'}`}></div>
                          <div className="flex-1">
                            <p className={`font-medium ${goal.completed ? 'line-through text-muted-foreground' : 'text-foreground'}`}>
                              {goal.title}
                            </p>
                          </div>
                          <span className={`px-2 py-1 text-xs rounded-full border ${priorityColors[goal.priority]}`}>
                            {goal.priority}
                          </span>
                        </div>
                      ))
                    }
                  </div>
                )}
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
};

export default SmartStudyPlanner;
