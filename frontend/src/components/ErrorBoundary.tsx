import { Component, type ReactNode } from 'react';

interface ErrorBoundaryProps {
  resetKey: string;
  children: ReactNode;
}

export class ErrorBoundary extends Component<ErrorBoundaryProps, { failed: boolean }> {
  state = { failed: false };

  static getDerivedStateFromError() {
    return { failed: true };
  }

  componentDidUpdate(previous: ErrorBoundaryProps) {
    if (this.state.failed && previous.resetKey !== this.props.resetKey) this.setState({ failed: false });
  }

  render() {
    if (!this.state.failed) return this.props.children;
    return (
      <div className="notice notice-error" role="alert">
        <p>Une erreur inattendue est survenue.</p>
        <button type="button" className="button button-small" onClick={() => window.location.reload()}>
          Recharger la page
        </button>
      </div>
    );
  }
}
