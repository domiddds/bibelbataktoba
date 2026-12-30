import React, { useEffect, useRef, useState } from 'react';
import { Check, ChevronDown, Globe } from 'lucide-react';
import type { AppLanguage } from '../lib/types';

/**
 * Custom 3:2 landscape tricolor flag for Batak Toba:
 * White (top), Red (middle), Black (bottom).
 */
export const BtFlagSvg: React.FC<{ width?: number; height?: number }> = ({
  width = 21,
  height = 14,
}) => (
  <svg
    width={width}
    height={height}
    viewBox="0 0 30 20"
    aria-hidden="true"
    className="rounded-[2px] shrink-0 border border-black/20"
  >
    <rect x="0" y="0" width="30" height="6.67" fill="#FFFFFF" />
    <rect x="0" y="6.67" width="30" height="6.67" fill="#CE1126" />
    <rect x="0" y="13.34" width="30" height="6.66" fill="#111111" />
  </svg>
);

export const FlagBadge: React.FC<{ lang: AppLanguage; size?: 'sm' | 'md' }> = ({
  lang,
  size = 'md',
}) => {
  if (lang === 'bt') {
    return <BtFlagSvg width={size === 'sm' ? 18 : 21} height={size === 'sm' ? 12 : 14} />;
  }
  const emoji = lang === 'en' ? '🇬🇧' : lang === 'id' ? '🇮🇩' : '🇻🇦';
  return (
    <span className={size === 'sm' ? 'text-sm leading-none' : 'text-base leading-none'} aria-hidden="true">
      {emoji}
    </span>
  );
};

export function langShortCode(lang: AppLanguage): string {
  switch (lang) {
    case 'bt':
      return 'BT';
    case 'en':
      return 'EN';
    case 'la':
      return 'LA';
    default:
      return 'ID';
  }
}

export function langDisplayName(lang: AppLanguage): string {
  switch (lang) {
    case 'bt':
      return 'Hata Batak Toba';
    case 'en':
      return 'English';
    case 'la':
      return 'Latina';
    default:
      return 'Bahasa Indonesia';
  }
}

/**
 * Top-right dropdown menu for global language selection on Beranda.
 * Supports dual Latin + Indonesian mode:
 * - Selecting Latin selects both Latin AND Indonesian (small Indonesian subtitle below titles).
 * - Unselecting Indonesian while Latin is active leaves Latin only.
 * - Deselecting Latin returns to Indonesian only.
 */
export const LanguageDropdown: React.FC<{
  language: AppLanguage;
  latinIncludeIndonesian: boolean;
  accent: string;
  onSelectLanguage: (lang: AppLanguage) => void;
  onToggleLatinIndonesian: (includeId: boolean) => void;
}> = ({
  language,
  latinIncludeIndonesian,
  accent,
  onSelectLanguage,
  onToggleLatinIndonesian,
}) => {
  const [open, setOpen] = useState(false);
  const boxRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    if (!open) return;
    const handler = (e: MouseEvent) => {
      if (boxRef.current && !boxRef.current.contains(e.target as Node)) {
        setOpen(false);
      }
    };
    document.addEventListener('mousedown', handler);
    return () => document.removeEventListener('mousedown', handler);
  }, [open]);

  const options: AppLanguage[] = ['en', 'id', 'la', 'bt'];

  return (
    <div ref={boxRef} className="relative shrink-0">
      <button
        type="button"
        onClick={() => setOpen((v) => !v)}
        aria-label="Pilih bahasa aplikasi"
        className="inline-flex items-center gap-1.5 px-2.5 py-2 rounded-full border text-xs font-bold cursor-pointer transition hover:opacity-90"
        style={{
          borderColor: 'var(--border)',
          backgroundColor: 'var(--surface)',
          color: 'var(--text)',
        }}
      >
        <Globe size={14} style={{ color: accent }} />
        <FlagBadge lang={language} size="sm" />
        <span>
          {langShortCode(language)}
          {language === 'la' && latinIncludeIndonesian ? '+ID' : ''}
        </span>
        <ChevronDown size={13} className="opacity-70" />
      </button>

      {open && (
        <div
          className="absolute right-0 top-12 z-40 w-56 rounded-2xl border p-1.5 shadow-2xl space-y-0.5"
          style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
        >
          {options.map((opt) => {
            const isSelected =
              language === opt ||
              (opt === 'id' && language === 'la' && latinIncludeIndonesian);
            return (
              <button
                key={opt}
                type="button"
                onClick={() => {
                  if (opt === 'la') {
                    if (language === 'la') {
                      // Deselecting Latin turns into Indonesian only
                      onSelectLanguage('id');
                      onToggleLatinIndonesian(false);
                      setOpen(false);
                    } else {
                      // Selecting Latin enables both Latin + Indonesian
                      onSelectLanguage('la');
                      onToggleLatinIndonesian(true);
                    }
                  } else if (opt === 'id' && language === 'la') {
                    // Toggle Indonesian subtitle inside Latin mode
                    onToggleLatinIndonesian(!latinIncludeIndonesian);
                  } else {
                    onSelectLanguage(opt);
                    onToggleLatinIndonesian(false);
                    setOpen(false);
                  }
                }}
                className="w-full flex items-center justify-between gap-2 px-3 py-2.5 rounded-xl text-left text-xs transition cursor-pointer hover:opacity-90"
                style={{
                  backgroundColor: isSelected ? `${accent}18` : 'transparent',
                  color: isSelected ? accent : 'var(--text)',
                  fontWeight: isSelected ? 700 : 500,
                }}
              >
                <span className="inline-flex items-center gap-2.5">
                  <FlagBadge lang={opt} />
                  <span>
                    <span className="font-bold">{langShortCode(opt)}</span>
                    <span className="ml-1.5 opacity-75 font-normal">{langDisplayName(opt)}</span>
                  </span>
                </span>
                {isSelected && <Check size={15} style={{ color: accent }} />}
              </button>
            );
          })}
          {language === 'la' && (
            <p
              className="px-3 py-1.5 text-[10px] leading-snug border-t mt-1"
              style={{ borderColor: 'var(--border)', color: 'var(--text-muted)' }}
            >
              {latinIncludeIndonesian
                ? 'Mode ganda aktif. Ketuk ID untuk Latin saja, atau ketuk LA untuk kembali ke ID.'
                : 'Mode Latin saja. Ketuk ID untuk menampilkan teks pendamping Bahasa Indonesia.'}
            </p>
          )}
        </div>
      )}
    </div>
  );
};
