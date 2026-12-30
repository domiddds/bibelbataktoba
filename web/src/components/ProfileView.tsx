import React, { useState } from 'react';
import {
  Camera,
  ExternalLink,
  LogOut,
  Save,
  ShieldCheck,
  Trash2,
} from 'lucide-react';
import type { LiturgicalPalette } from '../lib/liturgy';
import { i18n } from '../lib/i18n';
import type { AppLanguage } from '../lib/types';
import { PageHeader } from './ReaderViews';

interface ProfileViewProps {
  language: AppLanguage;
  latinIncludeIndonesian: boolean;
  displayName: string;
  email: string;
  photoUrl: string;
  isGoogleSignedIn: boolean;
  palette: LiturgicalPalette;
  darkTheme: boolean;
  onOpenMenu: () => void;
  onSaveProfile: (name: string, photoUrl: string) => void;
  onSignOut: () => void;
  onDeleteAccount: () => Promise<void>;
  onToast: (m: string) => void;
}

export const ProfileView: React.FC<ProfileViewProps> = ({
  language,
  latinIncludeIndonesian,
  displayName,
  email,
  photoUrl,
  isGoogleSignedIn,
  palette,
  darkTheme,
  onOpenMenu,
  onSaveProfile,
  onSignOut,
  onDeleteAccount,
  onToast,
}) => {
  const accent = darkTheme ? palette.accentOnDark : palette.accentOnLight;
  const onAccent = darkTheme ? palette.onAccentOnDark : palette.onAccentOnLight;
  const [nameDraft, setNameDraft] = useState(displayName);
  const [photoDraft, setPhotoDraft] = useState(photoUrl);
  const [showDeleteModal, setShowDeleteModal] = useState(false);
  const [deleting, setDeleting] = useState(false);

  const showIdSub = language === 'la' && latinIncludeIndonesian;
  const initials = (nameDraft || displayName || 'BK')
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((p) => p[0]?.toUpperCase() || '')
    .join('');

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    if (file.size > 1_500_000) {
      onToast('Ukuran foto maksimal 1.5 MB.');
      return;
    }
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        setPhotoDraft(reader.result);
      }
    };
    reader.readAsDataURL(file);
  };

  return (
    <div className="space-y-5">
      <PageHeader
        title={i18n.profileTitle(language)}
        latinSubTitle={showIdSub ? 'Profil' : undefined}
        onOpenMenu={onOpenMenu}
        accent={accent}
      />

      {/* Avatar & Name Editor Card */}
      <div
        className="rounded-3xl border p-6 space-y-5"
        style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
      >
        <div className="flex flex-col sm:flex-row items-center gap-5">
          <div className="relative">
            <div
              className="w-24 h-24 rounded-full overflow-hidden flex items-center justify-center border-2"
              style={{
                borderColor: accent,
                backgroundColor: 'var(--surface-elevated)',
                color: accent,
              }}
            >
              {photoDraft ? (
                <img src={photoDraft} alt={nameDraft} className="w-full h-full object-cover" />
              ) : (
                <span className="font-display font-bold text-2xl">{initials}</span>
              )}
            </div>
            <label
              className="absolute -bottom-1 -right-1 w-9 h-9 rounded-full flex items-center justify-center border cursor-pointer shadow-lg hover:opacity-90"
              style={{
                backgroundColor: accent,
                color: onAccent,
                borderColor: 'var(--surface)',
              }}
              aria-label="Ubah foto profil"
            >
              <Camera size={16} />
              <input
                type="file"
                accept="image/*"
                onChange={handleFileChange}
                className="sr-only"
              />
            </label>
          </div>
          <div className="flex-1 w-full space-y-3">
            <div>
              <label className="block text-xs font-semibold mb-1" style={{ color: 'var(--text-muted)' }}>
                Nama Tampilan
              </label>
              <input
                value={nameDraft}
                onChange={(e) => setNameDraft(e.target.value)}
                placeholder="Nama lengkap atau panggilan"
                className="w-full rounded-xl border px-3.5 py-2.5 text-sm bg-transparent outline-none"
                style={{ borderColor: 'var(--border)' }}
              />
            </div>
            <div>
              <label className="block text-xs font-semibold mb-1" style={{ color: 'var(--text-muted)' }}>
                URL Foto Profil (opsional)
              </label>
              <input
                value={photoDraft.startsWith('data:') ? '' : photoDraft}
                onChange={(e) => setPhotoDraft(e.target.value)}
                placeholder={photoDraft.startsWith('data:') ? 'Foto lokal dipilih' : 'https://...'}
                className="w-full rounded-xl border px-3.5 py-2 text-xs bg-transparent outline-none"
                style={{ borderColor: 'var(--border)' }}
              />
            </div>
          </div>
        </div>

        <button
          type="button"
          onClick={() => {
            onSaveProfile(nameDraft.trim() || 'Sahabat Beriman', photoDraft.trim());
            onToast('Profil berhasil diperbarui.');
          }}
          className="w-full py-2.5 rounded-xl text-sm font-semibold inline-flex items-center justify-center gap-2 cursor-pointer hover:opacity-90"
          style={{ backgroundColor: accent, color: onAccent }}
        >
          <Save size={16} /> Simpan Profil
        </button>
      </div>

      {/* Email & Password Security Card */}
      <div
        className="rounded-3xl border p-5 space-y-4"
        style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
      >
        <div>
          <p className="text-xs font-semibold" style={{ color: 'var(--text-muted)' }}>
            Email Akun
          </p>
          <p className="text-sm font-semibold mt-0.5">{email || 'Belum masuk dengan Google'}</p>
          {isGoogleSignedIn && (
            <p className="text-xs mt-1 leading-relaxed" style={{ color: 'var(--text-muted)' }}>
              Email dan kata sandi dikelola langsung oleh Akun Google Anda demi keamanan.
            </p>
          )}
        </div>

        <a
          href="https://myaccount.google.com/security"
          target="_blank"
          rel="noopener noreferrer"
          className="w-full py-2.5 px-4 rounded-xl border text-sm font-semibold inline-flex items-center justify-between gap-2 hover:opacity-85"
          style={{ borderColor: 'var(--border)', color: accent }}
        >
          <span className="inline-flex items-center gap-2">
            <ShieldCheck size={16} /> Keamanan &amp; Kata Sandi Google
          </span>
          <ExternalLink size={15} />
        </a>
      </div>

      {/* Sign Out & Delete Account Card */}
      <div
        className="rounded-3xl border p-5 space-y-3"
        style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
      >
        <button
          type="button"
          onClick={onSignOut}
          className="w-full py-2.5 rounded-xl border text-sm font-semibold inline-flex items-center justify-center gap-2 cursor-pointer hover:opacity-85"
          style={{ borderColor: 'var(--border)' }}
        >
          <LogOut size={16} /> Keluar
        </button>

        <button
          type="button"
          onClick={() => setShowDeleteModal(true)}
          className="w-full py-2.5 rounded-xl border text-sm font-semibold inline-flex items-center justify-center gap-2 cursor-pointer hover:opacity-85 text-red-400 border-red-500/40"
        >
          <Trash2 size={16} /> Hapus Akun
        </button>
      </div>

      {showDeleteModal && (
        <div
          className="fixed inset-0 z-50 bg-black/70 backdrop-blur-xs flex items-center justify-center p-4"
          onClick={() => !deleting && setShowDeleteModal(false)}
        >
          <div
            className="w-full max-w-sm rounded-3xl border p-6 space-y-4 shadow-2xl"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
            onClick={(e) => e.stopPropagation()}
          >
            <h3 className="font-display font-bold text-xl text-red-400">Hapus Akun?</h3>
            <p className="text-sm leading-relaxed" style={{ color: 'var(--text-muted)' }}>
              {isGoogleSignedIn
                ? 'Akun Firebase Anda akan dihapus permanen. Untuk keamanan, Google mungkin meminta Anda masuk ulang terlebih dahulu.'
                : 'Data profil lokal di browser ini akan dibersihkan.'}
            </p>
            <div className="flex items-center gap-2.5 pt-1">
              <button
                type="button"
                disabled={deleting}
                onClick={() => setShowDeleteModal(false)}
                className="flex-1 py-2.5 rounded-xl border text-sm font-semibold cursor-pointer"
                style={{ borderColor: 'var(--border)' }}
              >
                Batal
              </button>
              <button
                type="button"
                disabled={deleting}
                onClick={async () => {
                  setDeleting(true);
                  try {
                    await onDeleteAccount();
                    setShowDeleteModal(false);
                  } finally {
                    setDeleting(false);
                  }
                }}
                className="flex-1 py-2.5 rounded-xl bg-red-600 text-white text-sm font-semibold cursor-pointer disabled:opacity-50"
              >
                {deleting ? 'Menghapus...' : 'Ya, Hapus'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
