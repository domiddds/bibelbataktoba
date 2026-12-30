import React from 'react';

interface IconProps {
  size?: number;
  className?: string;
}

const baseProps = (size = 18, className = '') => ({
  width: size,
  height: size,
  viewBox: '0 0 24 24',
  fill: 'none',
  stroke: 'currentColor',
  strokeWidth: 1.8,
  strokeLinecap: 'round' as const,
  strokeLinejoin: 'round' as const,
  className,
  'aria-hidden': true,
});

/** Rosary: central cross surrounded by circular beads (dots). */
export const RosaryIcon: React.FC<IconProps> = ({ size = 18, className }) => {
  const beads = Array.from({ length: 10 }).map((_, i) => {
    const a = (2 * Math.PI * i) / 10 - Math.PI / 2;
    return { cx: 12 + 8.4 * Math.cos(a), cy: 12 + 8.8 * Math.sin(a) };
  });
  return (
    <svg {...baseProps(size, className)}>
      {beads.map((b, i) => (
        <circle key={i} cx={b.cx} cy={b.cy} r={1.35} fill="currentColor" stroke="none" />
      ))}
      <path d="M12 7.6v8.8M8.8 10.6h6.4" strokeWidth={2} />
    </svg>
  );
};

/** Tata Perayaan Ekaristi: consecrated Host (Body of Christ) above a Chalice (cup). */
export const EucharistIcon: React.FC<IconProps> = ({ size = 18, className }) => (
  <svg {...baseProps(size, className)}>
    <circle cx={12} cy={5.4} r={3.2} />
    <path d="M12 3.6v3.6M10.3 5.1h3.4" strokeWidth={1.3} />
    <path d="M6.6 10.5h10.8c-.1 3.8-2.4 6-5.4 6s-5.3-2.2-5.4-6Z" />
    <path d="M12 16.5v4.1M10.3 18.4h3.4M7.8 21h8.4" />
  </svg>
);

/** Tata Perayaan Liturgi Sabda: open book with a cross on the right page. */
export const LiturgyWordIcon: React.FC<IconProps> = ({ size = 18, className }) => (
  <svg {...baseProps(size, className)}>
    <path d="M12 6.4C10.2 5.2 6.4 4.8 3 5.4v12.8c3.4-.6 7.2-.2 9 1.1 1.8-1.3 5.6-1.7 9-1.1V5.4c-3.4-.6-7.2-.2-9 1Z" />
    <path d="M12 6.4v12.9" />
    <path d="M5.6 9.4h4M5.6 12.2h4M5.6 15h2.8" strokeWidth={1.3} />
    <path d="M16.5 8.6V15M14.3 11h4.4" strokeWidth={1.65} />
  </svg>
);

/** Magisterium: teaching authority shield with papal cross. */
export const MagisteriumIcon: React.FC<IconProps> = ({ size = 18, className }) => (
  <svg {...baseProps(size, className)}>
    <path d="M12 2.8 19.5 5.6v6.2c0 4.6-3.2 7.8-7.5 9.5-4.3-1.7-7.5-4.9-7.5-9.5V5.6Z" />
    <path d="M12 7.2v9.6M9 10.4h6M10.1 8.4h3.8" />
  </svg>
);

/** Puji Syukur (Variant 1): closed book with left spine and classic Latin cross. */
export const PujiSyukurIcon: React.FC<IconProps> = ({ size = 18, className }) => (
  <svg {...baseProps(size, className)}>
    <path d="M6.2 3.2h12.4c.8 0 1.4.6 1.4 1.4v14.8c0 .8-.6 1.4-1.4 1.4H6.2C5 20.8 4 19.8 4 18.6V5.4c0-1.2 1-2.2 2.2-2.2Z" />
    <path d="M7.4 3.2v17.6" />
    <path d="M13.7 7.2v9.2M10.5 10.6h6.4" />
  </svg>
);

/** Madah Bakti (Variant 2): closed book with cross in a circular halo and bookmark ribbon. */
export const MadahBaktiIcon: React.FC<IconProps> = ({ size = 18, className }) => (
  <svg {...baseProps(size, className)}>
    <path d="M5.8 3h12.8v15.8H5.8c-1 0-1.8-.8-1.8-1.8V4.8C4 3.8 4.8 3 5.8 3Z" />
    <path d="M4 17v2.6c0 .8.8 1.4 1.8 1.4h12.8" />
    <path d="M13.8 18.8V22l1.5-1.1 1.5 1.1v-3.2" />
    <circle cx={11.4} cy={10.8} r={4.3} strokeWidth={1.35} />
    <path d="M11.4 7.6V14M8.8 10.4h5.2" strokeWidth={1.6} />
  </svg>
);

/** BETK (Variant 3): closed book with diamond-framed cross (Batak motif) and clasp bands. */
export const BetkIcon: React.FC<IconProps> = ({ size = 18, className }) => (
  <svg {...baseProps(size, className)}>
    <path d="M5.6 3H19c.6 0 1 .5 1 1.1v15.8c0 .6-.4 1.1-1 1.1H5.6C4.7 21 4 20.3 4 19.4V4.6C4 3.7 4.7 3 5.6 3Z" />
    <path d="M4 7.4h2.6M4 16.6h2.6" />
    <path d="M13 6.2 18 12l-5 5.8L8 12Z" strokeWidth={1.35} />
    <path d="M13 8.9v6.2M10.5 11.7h5" strokeWidth={1.6} />
  </svg>
);

export function hymnBookIcon(book: string, size = 18) {
  if (book === 'PUJI_SYUKUR') return <PujiSyukurIcon size={size} />;
  if (book === 'MADAH_BAKTI') return <MadahBaktiIcon size={size} />;
  return <BetkIcon size={size} />;
}
