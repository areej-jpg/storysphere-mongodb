import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { NavLink } from 'react-router-dom';
import {
  cancelWatchParty,
  createWatchParty,
  fetchWatchParties,
  joinWatchParty,
  leaveWatchParty,
  postWatchPartyMessage,
} from '@infrastructure/api/watchPartyApi';
import { isAuthenticated } from '@infrastructure/auth/session';
import type { CreateWatchPartyPayload, WatchParty } from '@domain/watch-party/types';
import { getApiErrorMessage } from '@infrastructure/api/errors';

function localDateTimeValue(date: Date): string {
  const local = new Date(date.getTime() - date.getTimezoneOffset() * 60_000);
  return local.toISOString().slice(0, 16);
}

function initialStartTime(): string {
  const nextDay = new Date();
  nextDay.setDate(nextDay.getDate() + 1);
  nextDay.setMinutes(0, 0, 0);
  return localDateTimeValue(nextDay);
}

function formatStartTime(value: string): string {
  return new Date(value).toLocaleString(undefined, {
    dateStyle: 'full',
    timeStyle: 'short',
  });
}

export function WatchPartiesPage() {
  const authenticated = isAuthenticated();
  const [parties, setParties] = useState<WatchParty[]>([]);
  const [movieTitle, setMovieTitle] = useState('');
  const [description, setDescription] = useState('');
  const [startsAt, setStartsAt] = useState(initialStartTime);
  const [messageDrafts, setMessageDrafts] = useState<Record<number, string>>({});
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const loadParties = useCallback(async () => {
    setError(null);
    try {
      setParties(await fetchWatchParties());
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not load watch parties.'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadParties();
  }, [loadParties]);

  function replaceParty(updated: WatchParty) {
    setParties((current) => current.map((party) => party.id === updated.id ? updated : party));
  }

  async function handleCreate(event: FormEvent) {
    event.preventDefault();
    if (!authenticated || busy) return;
    setBusy(true);
    setError(null);
    try {
      const payload: CreateWatchPartyPayload = {
        movieTitle: movieTitle.trim(),
        description: description.trim(),
        startsAt: new Date(startsAt).toISOString(),
      };
      const created = await createWatchParty(payload);
      setParties((current) => [...current, created].sort(
        (a, b) => new Date(a.startsAt).getTime() - new Date(b.startsAt).getTime(),
      ));
      setMovieTitle('');
      setDescription('');
      setStartsAt(initialStartTime());
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not create this watch party.'));
    } finally {
      setBusy(false);
    }
  }

  async function handleJoin(party: WatchParty) {
    setBusy(true);
    setError(null);
    try {
      replaceParty(await joinWatchParty(party.id));
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not join this watch party.'));
    } finally {
      setBusy(false);
    }
  }

  async function handleLeave(party: WatchParty) {
    setBusy(true);
    setError(null);
    try {
      replaceParty(await leaveWatchParty(party.id));
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not leave this watch party.'));
    } finally {
      setBusy(false);
    }
  }

  async function handleCancel(party: WatchParty) {
    if (!window.confirm(`Cancel the watch party for "${party.movieTitle}"?`)) return;
    setBusy(true);
    setError(null);
    try {
      await cancelWatchParty(party.id);
      setParties((current) => current.filter((item) => item.id !== party.id));
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not cancel this watch party.'));
    } finally {
      setBusy(false);
    }
  }

  async function handleMessage(event: FormEvent, party: WatchParty) {
    event.preventDefault();
    const body = messageDrafts[party.id]?.trim();
    if (!body || busy) return;
    setBusy(true);
    setError(null);
    try {
      const message = await postWatchPartyMessage(party.id, body);
      replaceParty({ ...party, messages: [...party.messages, message] });
      setMessageDrafts((current) => ({ ...current, [party.id]: '' }));
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not post your message.'));
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="mx-auto max-w-5xl space-y-8 pb-12">
      <header className="rounded-2xl border border-ink/8 bg-gradient-to-br from-teal/[0.09] via-paper to-sand/[0.16] p-6 sm:p-8">
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">Community</p>
        <h1 className="mt-2 font-display text-3xl font-semibold tracking-tight text-ink sm:text-4xl">
          Movie watch parties
        </h1>
        <p className="mt-3 max-w-2xl text-sm leading-relaxed text-ink-soft/75">
          Pick a film, set a time, and bring people together. Parties include an RSVP list
          and an attendee discussion space; playback happens on your own streaming service.
        </p>
      </header>

      {error ? <p role="alert" className="rounded-lg bg-red-50 px-4 py-3 text-sm text-red-800">{error}</p> : null}

      <section className="rounded-2xl border border-ink/8 bg-white/70 p-5 sm:p-7">
        <h2 className="font-display text-xl font-semibold text-ink">Host a watch party</h2>
        {authenticated ? (
          <form onSubmit={handleCreate} className="mt-5 grid gap-4 sm:grid-cols-2">
            <label className="text-sm font-medium text-ink/70">
              Movie
              <input
                required
                maxLength={160}
                value={movieTitle}
                onChange={(event) => setMovieTitle(event.target.value)}
                placeholder="What are we watching?"
                className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2 text-ink outline-none focus:border-teal"
              />
            </label>
            <label className="text-sm font-medium text-ink/70">
              Start time
              <input
                required
                type="datetime-local"
                min={localDateTimeValue(new Date(Date.now() + 60_000))}
                value={startsAt}
                onChange={(event) => setStartsAt(event.target.value)}
                className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2 text-ink outline-none focus:border-teal"
              />
            </label>
            <label className="text-sm font-medium text-ink/70 sm:col-span-2">
              Invitation details <span className="font-normal text-ink/40">(optional)</span>
              <textarea
                maxLength={2000}
                rows={3}
                value={description}
                onChange={(event) => setDescription(event.target.value)}
                placeholder="Add a theme, discussion prompt, or anything guests should know."
                className="mt-1 w-full resize-y rounded-lg border border-ink/15 bg-white px-3 py-2 text-ink outline-none focus:border-teal"
              />
            </label>
            <div className="sm:col-span-2">
              <button
                type="submit"
                disabled={busy || !movieTitle.trim() || !startsAt}
                className="bg-teal px-5 py-2.5 text-sm font-semibold text-mist transition hover:bg-teal-deep disabled:opacity-50"
              >
                {busy ? 'Working…' : 'Create watch party'}
              </button>
            </div>
          </form>
        ) : (
          <p className="mt-3 text-sm text-ink/60">
            <NavLink to="/login" className="font-semibold text-teal hover:text-teal-deep">Sign in</NavLink>
            {' '}to host, join, and chat in a watch party.
          </p>
        )}
      </section>

      <section>
        <div className="flex items-end justify-between gap-4">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">Coming up</p>
            <h2 className="mt-1 font-display text-2xl font-semibold text-ink">Open invitations</h2>
          </div>
          <button type="button" onClick={() => void loadParties()} className="text-sm font-semibold text-teal hover:text-teal-deep">
            Refresh
          </button>
        </div>
        {loading ? <p className="mt-5 text-sm text-ink/50">Loading watch parties…</p> : null}
        {!loading && parties.length === 0 ? (
          <p className="mt-5 rounded-xl border border-dashed border-ink/15 p-6 text-sm text-ink/55">
            No upcoming parties yet. Host the first one and invite the community.
          </p>
        ) : null}
        <ul className="mt-5 space-y-5">
          {parties.map((party) => (
            <li key={party.id} className="rounded-2xl border border-ink/8 bg-white/70 p-5 sm:p-6">
              <div className="flex flex-wrap items-start justify-between gap-4">
                <div>
                  <p className="text-xs font-semibold uppercase tracking-wide text-teal">{formatStartTime(party.startsAt)}</p>
                  <h3 className="mt-2 font-display text-2xl font-semibold text-ink">{party.movieTitle}</h3>
                  <p className="mt-1 text-sm text-ink/55">Hosted by {party.hostName}</p>
                </div>
                <div className="flex flex-wrap items-center gap-2">
                  {party.isHost ? (
                    <button type="button" disabled={busy} onClick={() => void handleCancel(party)} className="rounded-md border border-red-200 px-3 py-2 text-sm font-semibold text-red-700 hover:bg-red-50 disabled:opacity-50">
                      Cancel party
                    </button>
                  ) : authenticated ? (
                    <button
                      type="button"
                      disabled={busy}
                      onClick={() => void (party.isAttending ? handleLeave(party) : handleJoin(party))}
                      className={party.isAttending ? 'rounded-md border border-ink/15 px-4 py-2 text-sm font-semibold text-ink hover:border-teal/40 disabled:opacity-50' : 'rounded-md bg-teal px-4 py-2 text-sm font-semibold text-mist hover:bg-teal-deep disabled:opacity-50'}
                    >
                      {party.isAttending ? 'Leave party' : 'Join party'}
                    </button>
                  ) : (
                    <NavLink to="/login" className="rounded-md bg-teal px-4 py-2 text-sm font-semibold text-mist hover:bg-teal-deep">
                      Sign in to join
                    </NavLink>
                  )}
                  <span className="rounded-md bg-teal/8 px-3 py-2 text-sm text-teal-deep">
                    {party.attendees.length} attending
                  </span>
                </div>
              </div>

              {party.description ? <p className="mt-4 whitespace-pre-wrap text-sm leading-relaxed text-ink-soft/80">{party.description}</p> : null}
              <ul className="mt-3 flex flex-wrap gap-2" aria-label="Attendees">
                {party.attendees.map((attendee) => (
                  <li key={attendee.userId} className="rounded-full bg-paper px-3 py-1 text-xs text-ink/60">
                    {attendee.displayName}{attendee.userId === party.hostUserId ? ' · host' : ''}
                  </li>
                ))}
              </ul>

              <div className="mt-5 border-t border-ink/8 pt-4">
                <h4 className="text-sm font-semibold text-ink">Attendee discussion · {party.messages.length}</h4>
                {party.messages.length ? (
                  <ul className="mt-3 space-y-2">
                    {party.messages.map((message) => (
                      <li key={message.id} className="rounded-lg bg-paper/70 px-3 py-2">
                        <p className="text-xs font-semibold text-ink/65">{message.authorName}</p>
                        <p className="mt-1 whitespace-pre-wrap text-sm text-ink-soft/80">{message.body}</p>
                      </li>
                    ))}
                  </ul>
                ) : <p className="mt-2 text-sm text-ink/45">No messages yet.</p>}
                {authenticated && party.isAttending ? (
                  <form onSubmit={(event) => void handleMessage(event, party)} className="mt-3 flex gap-2">
                    <input
                      value={messageDrafts[party.id] ?? ''}
                      maxLength={1000}
                      onChange={(event) => setMessageDrafts((current) => ({ ...current, [party.id]: event.target.value }))}
                      placeholder="Message the attendees…"
                      className="min-w-0 flex-1 rounded-lg border border-ink/15 bg-white px-3 py-2 text-sm outline-none focus:border-teal"
                    />
                    <button type="submit" disabled={busy || !messageDrafts[party.id]?.trim()} className="bg-ink/90 px-4 py-2 text-sm font-semibold text-mist disabled:opacity-50">
                      Post
                    </button>
                  </form>
                ) : null}
              </div>
            </li>
          ))}
        </ul>
      </section>
    </div>
  );
}
