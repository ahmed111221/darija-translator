import { useMemo, useState } from "react";
import {
  ActivityIndicator,
  KeyboardAvoidingView,
  Platform,
  Pressable,
  SafeAreaView,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View
} from "react-native";
import { StatusBar } from "expo-status-bar";

const API_URL = Platform.OS === "android"
  ? "http://10.0.2.2:8080/darija-translator/api/translator"
  : "http://localhost:8080/darija-translator/api/translator";

const USERNAME = "admin";
const PASSWORD = "admin123";

export default function App() {
  const [text, setText] = useState("");
  const [translation, setTranslation] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const canSubmit = useMemo(() => text.trim().length > 0 && !loading, [text, loading]);

  async function translate() {
    setError("");
    setTranslation("");
    setLoading(true);
    try {
      const url = `${API_URL}?text=${encodeURIComponent(text.trim())}`;
      const response = await fetch(url, {
        headers: {
          Username: USERNAME,
          Password: PASSWORD
        }
      });
      const body = await response.json().catch(() => ({}));
      if (!response.ok) {
        const raw = body.error || `HTTP ${response.status}`;
        throw new Error(raw.length > 80 ? "Translation failed. Please try again." : raw);
      }
      setTranslation(body.translation || "");
    } catch (err) {
      setError(err.message || "Cannot reach the WildFly API.");
    } finally {
      setLoading(false);
    }
  }

  function speak() {
    try {
      // eslint-disable-next-line global-require
      const Speech = require("expo-speech");
      Speech.speak(translation, { language: "ar" });
    } catch (e) {
      setError("Read aloud is not available on this device.");
    }
  }

  return (
    <SafeAreaView style={styles.safe}>
      <StatusBar style="light" />
      <KeyboardAvoidingView style={styles.flex} behavior={Platform.OS === "ios" ? "padding" : undefined}>
        <ScrollView contentContainerStyle={styles.container} keyboardShouldPersistTaps="handled">
          <Text style={styles.title}>Darija Translator</Text>
          <Text style={styles.subtitle}>English to Moroccan Darija</Text>
          <TextInput
            style={[styles.input, styles.area]}
            multiline
            placeholder="Type English text"
            placeholderTextColor="#9a8f86"
            value={text}
            onChangeText={setText}
          />
          <Pressable style={[styles.button, !canSubmit && styles.disabled]} onPress={translate} disabled={!canSubmit}>
            {loading ? <ActivityIndicator color="#1b0e12" /> : <Text style={styles.buttonText}>Translate</Text>}
          </Pressable>
          {translation ? (
            <View style={styles.result}>
              <Text style={styles.label}>Darija</Text>
              <Text style={styles.translation}>{translation}</Text>
              <Pressable onPress={speak}>
                <Text style={styles.speak}>Read aloud</Text>
              </Pressable>
            </View>
          ) : null}
          {error ? <Text style={styles.error}>{error}</Text> : null}
        </ScrollView>
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safe: { flex: 1, backgroundColor: "#16131a" },
  flex: { flex: 1 },
  container: { padding: 20, gap: 12 },
  title: { color: "#d4af37", fontSize: 28, fontWeight: "700" },
  subtitle: { color: "#c8bfb4", marginBottom: 8 },
  input: {
    borderWidth: 1,
    borderColor: "#3a3230",
    borderRadius: 12,
    color: "#f4efe8",
    padding: 12,
    minHeight: 48,
    backgroundColor: "#221c22"
  },
  area: { minHeight: 120, textAlignVertical: "top" },
  button: {
    backgroundColor: "#d4af37",
    borderRadius: 999,
    alignItems: "center",
    padding: 14
  },
  disabled: { opacity: 0.5 },
  buttonText: { fontWeight: "700", color: "#1b0e12" },
  result: { backgroundColor: "#2a1f24", borderRadius: 12, padding: 14, gap: 8 },
  label: { color: "#d4af37", textTransform: "uppercase", fontSize: 12 },
  translation: { color: "#fff", fontSize: 18 },
  speak: { color: "#d4af37", fontWeight: "700" },
  error: { color: "#ffb4b0" }
});
