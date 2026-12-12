import { useEffect, useMemo, useState } from 'react';
import './notifications.css';
import notificationApi from './notificationsApi';

const TYPES = ['Announcement', 'Promotion', 'Reminder', 'System Alert'];
const AUDIENCES = [
  { value: 'ALL_USERS', label: 'All Users' },
  { value: 'BOOKED_USERS', label: 'Only Booked Users' },
  { value: 'REGISTERED_USERS', label: 'Only Registered Users' },
  { value: 'CUSTOM_SEGMENT', label: 'Custom Segment' }
];
const AUDIENCE_ALIASES = {
  'all users': 'ALL_USERS', all: 'ALL_USERS',
  'booked users': 'BOOKED_USERS', 'only booked users': 'BOOKED_USERS',
  'registered users': 'REGISTERED_USERS', 'only registered users': 'REGISTERED_USERS',
  'custom segment': 'CUSTOM_SEGMENT'
};
const MAX_FILE_SIZE = 5 * 1024 * 1024;
const MAX_TITLE_LENGTH = 100;
const MAX_MESSAGE_LENGTH = 500;

function normalizeNotification(notification, index = 0) {
  if (!notification || typeof notification !== 'object') throw new Error('Notifications API returned an invalid notification record.');
  const rawType = String(notification.type || notification.notificationType || '').toLowerCase().replace(/[_-]+/g, ' ');
  const type = TYPES.find((item) => item.toLowerCase() === rawType);
  const title = notification.title || '';
  const message = notification.message || notification.body || '';
  if (!type) throw new Error(`Notifications API returned an unsupported notification type: ${rawType || 'empty'}.`);
  if (!title.trim() || !message.trim()) throw new Error('Notifications API returned a notification without a title or message.');
  const rawAudience = String(notification.audience || notification.targetAudience || 'ALL_USERS').toLowerCase().replace(/[_-]+/g, ' ');
  const audience = AUDIENCE_ALIASES[rawAudience] || notification.audience || 'ALL_USERS';
  if (!AUDIENCES.some((item) => item.value === audience)) throw new Error(`Notifications API returned an unsupported audience: ${audience}.`);
  const rawStatus = String(notification.status || (notification.scheduledAt ? 'Scheduled' : 'Sent')).toLowerCase();
  if (!['sent', 'scheduled'].includes(rawStatus)) throw new Error(`Notifications API returned an unsupported status: ${notification.status}.`);
  return {
    ...notification,
    id: String(notification.id ?? `notification-${index + 1}`),
    type,
    title,
    message,
    audience,
    customSegment: notification.customSegment || '',
    status: rawStatus === 'scheduled' ? 'Scheduled' : 'Sent',
    sentAt: notification.sentAt || notification.scheduledAt || notification.createdAt || '',
    mediaUrl: notification.mediaUrl || ''
  };
}

function normalizeNotifications(payload) {
  const records = Array.isArray(payload) ? payload : payload?.notifications || payload?.items;
  if (!Array.isArray(records)) throw new Error('Notifications API returned an unsupported data format.');
  return records.map(normalizeNotification);
}

function NotificationIcon({ type }) {
  const icon = type === 'Promotion' ? '%' : type === 'Reminder' ? '◷' : type === 'System Alert' ? '!' : '➤';
  return <span className={`notification-icon notification-icon-${type.toLowerCase().replace(/\s+/g, '-')}`} aria-hidden="true">{icon}</span>;
}

function formatDate(value) {
  if (!value) return '—';
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? '—' : new Intl.DateTimeFormat('en-IN', {
    day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit'
  }).format(date);
}

function getLocalDateTime() {
  const date = new Date();
  date.setSeconds(0, 0);
  date.setMinutes(date.getMinutes() + 1);
  return new Date(date.getTime() - date.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
}

export default function Notifications() {
  const [notifications, setNotifications] = useState([]);
  const [apiState, setApiState] = useState('loading');
  const [activeType, setActiveType] = useState('All Notifications');
  const [search, setSearch] = useState('');
  const [audienceFilter, setAudienceFilter] = useState('All Audiences');
  const [statusFilter, setStatusFilter] = useState('All Statuses');
  const [type, setType] = useState('Announcement');
  const [title, setTitle] = useState('');
  const [message, setMessage] = useState('');
  const [audience, setAudience] = useState('ALL_USERS');
  const [customSegment, setCustomSegment] = useState('');
  const [media, setMedia] = useState(null);
  const [sendMode, setSendMode] = useState('now');
  const [scheduledAt, setScheduledAt] = useState('');
  const [notice, setNotice] = useState('');
  const [isSending, setIsSending] = useState(false);

  useEffect(() => {
    let active = true;
    notificationApi.list().then((response) => {
      if (active) {
        setNotifications(normalizeNotifications(response));
        setApiState('connected');
      }
    }).catch((error) => {
      console.warn('Notifications API unavailable.', error);
      if (active) setApiState('error');
    });
    return () => { active = false; };
  }, []);

  const filteredNotifications = useMemo(() => {
    const query = search.trim().toLowerCase();
    return notifications.filter((notification) =>
      (activeType === 'All Notifications' || notification.type === activeType) &&
      (audienceFilter === 'All Audiences' || notification.audience === audienceFilter) &&
      (statusFilter === 'All Statuses' || notification.status === statusFilter) &&
      (!query || notification.title.toLowerCase().includes(query))
    );
  }, [activeType, audienceFilter, notifications, search, statusFilter]);

  const setMediaFile = (file) => {
    if (!file) return;
    if (!['image/jpeg', 'image/png'].includes(file.type)) return setNotice('Choose a JPG or PNG image.');
    if (file.size > MAX_FILE_SIZE) return setNotice('The image must be 5 MB or smaller.');
    setMedia(file);
    setNotice('');
  };

  const sendNotification = async (event) => {
    event.preventDefault();
    const cleanTitle = title.trim();
    const cleanMessage = message.trim();
    if (!cleanTitle || !cleanMessage) {
      setNotice('Enter a title and message before sending.');
      return;
    }
    if (audience === 'CUSTOM_SEGMENT' && !customSegment.trim()) {
      setNotice('Enter a name or rule for the custom segment.');
      return;
    }
    const isScheduled = sendMode === 'scheduled';
    if (isScheduled) {
      const scheduledTime = new Date(scheduledAt).getTime();
      const earliestScheduleTime = new Date(getLocalDateTime()).getTime();
      if (!scheduledAt || Number.isNaN(scheduledTime) || scheduledTime < earliestScheduleTime) {
        setNotice('Choose a future date and time to schedule this notification.');
        return;
      }
    }
    const draft = {
      type, title: cleanTitle, message: cleanMessage, audience,
      customSegment: audience === 'CUSTOM_SEGMENT' ? customSegment.trim() : '',
      status: isScheduled ? 'Scheduled' : 'Sent',
      scheduledAt: isScheduled ? new Date(scheduledAt).toISOString() : '',
      sentAt: isScheduled ? '' : new Date().toISOString()
    };
    setIsSending(true);
    try {
      let saved = { ...draft, id: `notification-${Date.now()}` };
      if (apiState === 'connected') {
        const formData = new FormData();
        Object.entries(draft).forEach(([key, value]) => formData.append(key, value));
        if (media) formData.append('media', media);
        const response = await notificationApi.create(formData);
        const result = response?.notification || response;
        saved = normalizeNotification({
          ...saved, ...(result && typeof result === 'object' ? result : {}), id: result?.id ?? saved.id
        });
      } else saved = normalizeNotification(saved);
      setNotifications((current) => [saved, ...current]);
      const action = isScheduled ? 'scheduled' : 'sent';
      setNotice(`Notification ${action}.`);
      setTitle(''); setMessage(''); setAudience('ALL_USERS'); setCustomSegment('');
      setMedia(null); setScheduledAt(''); setSendMode('now'); setActiveType('All Notifications'); setSearch('');
    } catch (error) {
      setNotice(`Sending notification failed: ${error.response?.data?.message || error.message || 'Unknown error'}`);
    } finally {
      setIsSending(false);
    }
  };

  const selectedAudienceLabel = (value) => AUDIENCES.find((item) => item.value === value)?.label || value;

  return (
    <main className="notifications-page">
      <header className="notifications-heading">
        <div><h1>Notifications</h1><p>Manage your broadcast messages</p></div>
        {apiState !== 'error' && <span className={`notifications-api-state ${apiState === 'connected' ? 'is-connected' : ''}`}>{apiState === 'loading' ? 'Connecting to API…' : 'Backend connected'}</span>}
      </header>

      {apiState === 'error' && <p className="notifications-demo-note">Notifications API is unavailable.</p>}

      <div className="notifications-layout">
        <section className="notifications-list-panel" aria-label="Notification history">
          <nav className="notification-tabs" aria-label="Filter by notification type">
            {['All Notifications', ...TYPES.filter((item) => item !== 'Reminder')].map((item) => (
              <button type="button" key={item} className={activeType === item ? 'is-active' : ''} onClick={() => setActiveType(item)}>{item === 'All Notifications' ? item : `${item}s`}</button>
            ))}
          </nav>

          <div className="notification-filters">
            <label className="notification-search"><span aria-hidden="true">⌕</span><input aria-label="Search notifications" value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Search Notifications" /></label>
            <label><span className="notification-sr-only">Filter by audience</span><select aria-label="Filter by audience" value={audienceFilter} onChange={(event) => setAudienceFilter(event.target.value)}>
              <option>All Audiences</option>{AUDIENCES.map((item) => <option key={item.value} value={item.value}>{item.label}</option>)}
            </select></label>
            <label><span className="notification-sr-only">Filter by status</span><select aria-label="Filter by status" value={statusFilter} onChange={(event) => setStatusFilter(event.target.value)}>
              <option>All Statuses</option><option>Sent</option><option>Scheduled</option>
            </select></label>
          </div>

          <div className="notification-table-head" aria-hidden="true"><span>Title &amp; Message</span><span>Type</span><span>Audience</span><span>Sent On</span><span>Status</span></div>
          <div className="notification-results" aria-live="polite">
            {filteredNotifications.length ? filteredNotifications.map((item) => (
              <article className="notification-row" key={item.id}>
                <NotificationIcon type={item.type} />
                <div className="notification-copy"><h2>{item.title}</h2><p>{item.message}</p></div>
                <span className={`notification-type-badge type-${item.type.toLowerCase().replace(/\s+/g, '-')}`}>{item.type}</span>
                <span className="notification-audience">{selectedAudienceLabel(item.audience)}</span>
                <time className="notification-date" dateTime={item.sentAt || undefined}>{formatDate(item.sentAt)}</time>
                <span className={`notification-status status-${item.status.toLowerCase()}`}>{item.status}</span>
              </article>
            )) : <p className="notification-empty">No notifications match these filters.</p>}
          </div>
        </section>

        <aside className="notification-compose-panel">
          <div className="notification-compose-banner"><span className="notification-send-icon" aria-hidden="true">➤</span><div><h2>Create New Notification</h2><p>Send a message, announcement or promotion to your users.</p></div></div>

          <form className="notification-form" onSubmit={sendNotification}>
            <fieldset className="notification-type-field">
              <legend>Notification Type</legend>
              <div className="notification-type-options">{TYPES.map((item) => <button type="button" key={item} className={type === item ? 'is-selected' : ''} onClick={() => setType(item)}>{item}</button>)}</div>
            </fieldset>

            <label className="notification-field"><span>Title</span><input value={title} onChange={(event) => setTitle(event.target.value)} maxLength={MAX_TITLE_LENGTH} placeholder="Enter notification title." required /><small>{title.length}/{MAX_TITLE_LENGTH}</small></label>
            <label className="notification-field"><span>Message</span><textarea value={message} onChange={(event) => setMessage(event.target.value)} maxLength={MAX_MESSAGE_LENGTH} placeholder="Enter your message here ..." rows={4} required /><small>{message.length}/{MAX_MESSAGE_LENGTH}</small></label>

            <fieldset className="notification-audience-field">
              <legend>Audience</legend>
              {AUDIENCES.map((item) => <label key={item.value}><input type="radio" name="notification-audience" value={item.value} checked={audience === item.value} onChange={() => setAudience(item.value)} /><span>{item.label}</span></label>)}
              {audience === 'CUSTOM_SEGMENT' && <input className="notification-segment-input" aria-label="Custom segment" value={customSegment} onChange={(event) => setCustomSegment(event.target.value)} placeholder="Segment name or rule" maxLength={100} />}
            </fieldset>

            <div className="notification-media-field">
              <span className="notification-field-title">Attach Media <small>(Optional)</small></span>
              <label className="notification-upload" onDragOver={(event) => event.preventDefault()} onDrop={(event) => { event.preventDefault(); setMediaFile(event.dataTransfer.files?.[0]); }}>
                <input type="file" accept="image/png,image/jpeg" onChange={(event) => setMediaFile(event.target.files?.[0])} />
                <span className="notification-upload-icon" aria-hidden="true">▧</span><span>{media ? media.name : 'Click to upload or drag and drop'}</span><small>JPG, PNG (Max 5MB)</small>
              </label>
              {media && <button className="notification-remove-media" type="button" onClick={() => setMedia(null)}>Remove image</button>}
            </div>

            <fieldset className="notification-send-mode">
              <legend>Send As</legend>
              <div>
                <button type="button" className={sendMode === 'now' ? 'is-selected' : ''} onClick={() => setSendMode('now')}>Send Now</button>
                <button type="button" className={sendMode === 'scheduled' ? 'is-selected' : ''} onClick={() => setSendMode('scheduled')}>Schedule Later</button>
              </div>
              {sendMode === 'scheduled' && <label className="notification-schedule-field"><span>Schedule date and time</span><input type="datetime-local" min={getLocalDateTime()} value={scheduledAt} onChange={(event) => setScheduledAt(event.target.value)} required /></label>}
            </fieldset>

            {notice && <p className="notification-notice" role="status">{notice}</p>}
            <button type="submit" className="notification-submit" disabled={isSending}><span aria-hidden="true">➤</span>{isSending ? 'Sending…' : sendMode === 'scheduled' ? 'Schedule Notification' : 'Send Notification'}</button>
          </form>
        </aside>
      </div>
    </main>
  );
}
