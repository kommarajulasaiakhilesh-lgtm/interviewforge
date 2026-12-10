import { useEffect, useRef, useState } from "react";
import { Button, Textarea } from "@/components/kit";

interface SpeechAlternative { transcript: string }
interface SpeechResult extends ArrayLike<SpeechAlternative> { isFinal: boolean }
interface SpeechResultEvent { resultIndex: number; results: ArrayLike<SpeechResult> }
interface SpeechRecognitionLike {
  lang: string;
  interimResults: boolean;
  onresult: ((event: SpeechResultEvent) => void) | null;
  onerror: ((event: { error: string }) => void) | null;
  onend: (() => void) | null;
  start(): void;
  stop(): void;
  abort(): void;
}
type SpeechRecognitionConstructor = new () => SpeechRecognitionLike;
type SpeechWindow = Window & {
  SpeechRecognition?: SpeechRecognitionConstructor;
  webkitSpeechRecognition?: SpeechRecognitionConstructor;
};

export function VoiceTranscriptEditor({ id, value, onChange, consent, onConsentChange, maxLength }: {
  id: string;
  value: string;
  onChange: (value: string) => void;
  consent: boolean;
  onConsentChange: (value: boolean) => void;
  maxLength: number;
}) {
  const recognition = useRef<SpeechRecognitionLike | null>(null);
  const valueRef = useRef(value);
  const [listening, setListening] = useState(false);
  const [interim, setInterim] = useState("");
  const [speechError, setSpeechError] = useState("");
  const supported = typeof window !== "undefined" && Boolean((window as SpeechWindow).SpeechRecognition || (window as SpeechWindow).webkitSpeechRecognition);

  useEffect(() => { valueRef.current = value; }, [value]);
  useEffect(() => () => { recognition.current?.abort?.(); }, []);

  function toggleListening() {
    if (listening) {
      recognition.current?.stop();
      setListening(false);
      return;
    }
    const speechWindow = window as SpeechWindow;
    const SpeechRecognition = speechWindow.SpeechRecognition ?? speechWindow.webkitSpeechRecognition;
    if (!SpeechRecognition) return;
    const instance = new SpeechRecognition();
    instance.lang = navigator.language || "en-US";
    instance.interimResults = true;
    instance.onresult = (event) => {
      const finalParts: string[] = [];
      const interimParts: string[] = [];
      for (let index = event.resultIndex; index < event.results.length; index++) {
        const phrase = event.results[index]?.[0]?.transcript?.trim();
        if (!phrase) continue;
        if (event.results[index]?.isFinal) finalParts.push(phrase);
        else interimParts.push(phrase);
      }
      if (finalParts.length) {
        const addition = finalParts.join(" ");
        const next = `${valueRef.current.trim()} ${addition}`.trim().slice(0, maxLength);
        valueRef.current = next;
        onChange(next);
      }
      setInterim(interimParts.join(" "));
    };
    instance.onerror = (event) => {
      setSpeechError(`Speech recognition stopped (${event.error}). You can type your answer instead.`);
      setListening(false);
    };
    instance.onend = () => { setListening(false); setInterim(""); recognition.current = null; };
    recognition.current = instance;
    setSpeechError("");
    setListening(true);
    instance.start();
  }

  return (
    <div className="space-y-3">
      {supported ? (
        <div className="flex flex-wrap items-center gap-3">
          <Button type="button" variant={listening ? "danger" : "secondary"} onClick={toggleListening}>
            {listening ? "Stop listening" : "Use microphone"}
          </Button>
          <span className="text-xs text-muted-foreground">Speech recognition runs in your browser. Review the transcript before saving it.</span>
        </div>
      ) : <p className="text-xs text-muted-foreground">This browser does not support speech recognition. Type your answer below.</p>}
      {speechError && <p role="status" className="text-sm text-warning-foreground">{speechError}</p>}
      {interim && <p aria-live="polite" className="rounded bg-muted p-2 text-sm text-muted-foreground">Listening: {interim}</p>}
      <Textarea id={id} maxLength={maxLength} value={value} onChange={(event) => onChange(event.target.value)} placeholder="Your reviewed transcript…" />
      <label className="flex items-start gap-2 text-sm">
        <input className="mt-1" type="checkbox" checked={consent} onChange={(event) => onConsentChange(event.target.checked)} />
        <span>I reviewed this transcript and consent to saving it with my interview. The audio itself is not uploaded or stored.</span>
      </label>
    </div>
  );
}

export function SpeakPrompt({ text }: { text: string }) {
  const [supported, setSupported] = useState(false);
  useEffect(() => setSupported(typeof window !== "undefined" && "speechSynthesis" in window), []);
  if (!supported) return null;
  return <Button type="button" variant="secondary" size="sm" onClick={() => {
    window.speechSynthesis.cancel();
    window.speechSynthesis.speak(new SpeechSynthesisUtterance(text));
  }}>Speak prompt</Button>;
}
