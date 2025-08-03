import React, { useState, useEffect } from "react";
import { Link, useLocation } from "react-router-dom";
import { createPageUrl } from "@/utils";
import { useAuth } from "@/contexts/AuthContext";
import { 
    Receipt, 
    BarChart3, 
    ShoppingCart, 
    Upload, 
    FileBarChart,
    Home,
    Moon,
    Sun,
    LogOut,
    User
} from "lucide-react";

const navigationItems = [
    {
        title: "Dashboard",
        url: createPageUrl("Dashboard"),
        icon: Home,
    },
    {
        title: "Capturar Cupom",
        url: createPageUrl("Captura"),
        icon: Upload,
    },
    {
        title: "Análise de Preços",
        url: createPageUrl("Analise"),
        icon: BarChart3,
    },
    {
        title: "Lista de Compras",
        url: createPageUrl("ListaCompras"),
        icon: ShoppingCart,
    },
    {
        title: "Relatórios",
        url: createPageUrl("Relatorios"),
        icon: FileBarChart,
    },
];

export default function Layout({ children, currentPageName }) {
    const location = useLocation();
    const [theme, setTheme] = useState('light');
    const { user, signOut } = useAuth();

    /**
     * Manipular logout do usuário
     */
    const handleLogout = async () => {
        try {
            await signOut();
        } catch (error) {
            console.error('Erro ao fazer logout:', error);
        }
    };

    useEffect(() => {
        const savedTheme = localStorage.getItem('theme') || 'light';
        setTheme(savedTheme);
    }, []);

    useEffect(() => {
        document.documentElement.setAttribute('data-theme', theme);
        localStorage.setItem('theme', theme);
    }, [theme]);

    const toggleTheme = () => {
        setTheme(prevTheme => (prevTheme === 'light' ? 'dark' : 'light'));
    };

    return (
        <div className="min-h-screen" style={{ transition: 'background-color 0.5s ease' }}>
            <style>{`
                :root[data-theme='light'] {
                    --neumorphic-light: #ffffff;
                    --neumorphic-dark: #d1d1d1;
                    --neumorphic-bg: #e0e0e0;
                    --text-primary: #333333;
                    --text-secondary: #666666;
                    --accent: #4a90e2;
                    --card-bg: #e0e0e0;
                    --inset-bg: #e0e0e0;
                }

                :root[data-theme='dark'] {
                    --neumorphic-light: #202e3b;
                    --neumorphic-dark: #06141d;
                    --neumorphic-bg: #11212d;
                    --text-primary: #ccd0cf;
                    --text-secondary: #6baab8;
                    --accent: #6baab8;
                    --card-bg: #11212d;
                    --inset-bg: #11212d;
                }

                .neumorphic {
                    background: var(--neumorphic-bg);
                    box-shadow: 8px 8px 16px var(--neumorphic-dark), -8px -8px 16px var(--neumorphic-light);
                    border: none;
                    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
                }

                .neumorphic-inset {
                    background: var(--neumorphic-bg);
                    box-shadow: inset 4px 4px 8px var(--neumorphic-dark), inset -4px -4px 8px var(--neumorphic-light);
                    border: none;
                }

                .neumorphic-pressed {
                    background: var(--neumorphic-bg);
                    box-shadow: inset 3px 3px 6px var(--neumorphic-dark), inset -3px -3px 6px var(--neumorphic-light);
                    transform: translateY(1px);
                }

                .neumorphic-hover:hover {
                    box-shadow: 12px 12px 24px var(--neumorphic-dark), -12px -12px 24px var(--neumorphic-light);
                    transform: translateY(-2px);
                }

                .neumorphic-button {
                    background: var(--neumorphic-bg);
                    box-shadow: 6px 6px 12px var(--neumorphic-dark), -6px -6px 12px var(--neumorphic-light);
                    border: none;
                    border-radius: 12px;
                    padding: 12px 24px;
                    color: var(--text-primary);
                    font-weight: 500;
                    cursor: pointer;
                    display: inline-flex;
                    align-items: center;
                    justify-content: center;
                    transition: all 0.2s ease;
                }

                .neumorphic-button:hover {
                    color: var(--accent);
                    box-shadow: 8px 8px 16px var(--neumorphic-dark), -8px -8px 16px var(--neumorphic-light);
                }

                .neumorphic-button:active {
                    box-shadow: inset 2px 2px 4px var(--neumorphic-dark), inset -2px -2px 4px var(--neumorphic-light);
                }

                .neumorphic-card {
                    background: var(--neumorphic-bg);
                    box-shadow: 10px 10px 20px var(--neumorphic-dark), -10px -10px 20px var(--neumorphic-light);
                    border-radius: 20px;
                    border: none;
                }

                body {
                    font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
                    background: var(--neumorphic-bg);
                    color: var(--text-primary);
                }
            `}</style>

            <div className="flex min-h-screen">
                {/* Sidebar */}
                <div className="w-64 p-6">
                    <div className="neumorphic-card p-6 h-full">
                        {/* Logo */}
                        <div className="flex items-center gap-3 mb-8">
                            <div className="neumorphic-inset p-3 rounded-xl">
                                <Receipt className="w-8 h-8 text-blue-600" />
                            </div>
                            <div>
                                <h2 className="text-xl font-bold text-gray-800" style={{ color: 'var(--text-primary)' }}>CupomSmart</h2>
                                <p className="text-xs text-gray-500" style={{ color: 'var(--text-secondary)' }}>Gestão Inteligente</p>
                            </div>
                        </div>

                        {/* Navigation */}
                        <nav className="space-y-3">
                            {navigationItems.map((item) => (
                                <Link
                                    key={item.title}
                                    to={item.url}
                                    className={`flex items-center gap-3 p-3 rounded-xl transition-all duration-200 ${
                                        location.pathname === item.url
                                            ? 'neumorphic-inset bg-blue-50' // Consider adapting this for dark theme if 'bg-blue-50' looks bad
                                            : 'hover:neumorphic'
                                    }`}
                                    style={{ 
                                        color: location.pathname === item.url ? 'var(--accent)' : 'var(--text-primary)',
                                        background: location.pathname === item.url ? 'var(--inset-bg)' : 'transparent',
                                    }}
                                >
                                    <item.icon className="w-5 h-5" style={{ color: location.pathname === item.url ? 'var(--accent)' : 'var(--text-primary)' }}/>
                                    <span className="font-medium">{item.title}</span>
                                </Link>
                            ))}
                        </nav>

                        {/* User Info */}
                        <div className="mt-8 neumorphic-inset p-4 rounded-xl">
                            <div className="flex items-center gap-3 mb-3">
                                <div className="neumorphic-inset p-2 rounded-lg">
                                    <User className="w-4 h-4" style={{ color: 'var(--accent)' }} />
                                </div>
                                <div className="flex-1 min-w-0">
                                    <p className="text-sm font-medium truncate" style={{ color: 'var(--text-primary)' }}>
                                        {user?.user_metadata?.display_name || user?.email?.split('@')[0] || 'Usuário'}
                                    </p>
                                    <p className="text-xs truncate" style={{ color: 'var(--text-secondary)' }}>
                                        {user?.email}
                                    </p>
                                </div>
                            </div>
                            <button
                                onClick={handleLogout}
                                className="w-full flex items-center justify-center gap-2 p-2 rounded-lg transition-all duration-200 hover:neumorphic"
                                style={{ color: 'var(--text-secondary)' }}
                            >
                                <LogOut className="w-4 h-4" />
                                <span className="text-sm">Sair</span>
                            </button>
                        </div>

                        {/* Stats Card */}
                        <div className="mt-4 neumorphic-inset p-4 rounded-xl">
                            <h3 className="text-sm font-medium text-gray-600 mb-2" style={{ color: 'var(--text-secondary)' }}>Resumo Mensal</h3>
                            <div className="space-y-2">
                                <div className="flex justify-between text-sm">
                                    <span className="text-gray-500" style={{ color: 'var(--text-secondary)' }}>Cupons</span>
                                    <span className="font-semibold" style={{ color: 'var(--text-primary)' }}>0</span>
                                </div>
                                <div className="flex justify-between text-sm">
                                    <span className="text-gray-500" style={{ color: 'var(--text-secondary)' }}>Economia</span>
                                    <span className="font-semibold text-green-600">R$ 0,00</span> {/* Green should remain consistent */}
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                {/* Main Content */}
                <div className="flex-1 p-6 relative">
                    <button
                        onClick={toggleTheme}
                        className="neumorphic-button absolute top-10 right-10 rounded-full p-3 h-12 w-12"
                        aria-label="Toggle theme"
                        style={{ color: 'var(--text-primary)' }} // Ensure button icon color adapts
                    >
                        {theme === 'light' ? <Moon className="w-5 h-5" /> : <Sun className="w-5 h-5" />}
                    </button>
                    <div className="neumorphic-card p-8 h-full rounded-3xl overflow-auto">
                        {children}
                    </div>
                </div>
            </div>
        </div>
    );
}
