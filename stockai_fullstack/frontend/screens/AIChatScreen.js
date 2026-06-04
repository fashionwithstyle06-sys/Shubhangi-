import React, { useState } from 'react';
import { View, Text, StyleSheet, TextInput, ScrollView, TouchableOpacity, KeyboardAvoidingView, Platform, ActivityIndicator } from 'react-native';
import { AppThemeColors } from '../App';

export default function AIChatScreen() {
  const [query, setQuery] = useState('');
  const [loading, setLoading] = useState(false);
  const [messages, setMessages] = useState([
    {
      id: 'welcome',
      sender: 'ai',
      isWelcomeJson: false,
      text: "👋 Hello! I am the StockAI research agent. Ask me anything about Indian stocks! Try: 'Should I buy Reliance today?'"
    }
  ]);

  const handleSend = () => {
    if (!query.trim()) return;

    const userMessage = {
      id: String(Date.now()),
      sender: 'user',
      text: query
    };

    setMessages(prev => [...prev, userMessage]);
    const activeQuery = query;
    setQuery('');
    setLoading(true);

    // Simulate API backend call to fastapi `/api/v1/ai/analyze`
    setTimeout(() => {
      let mockAiOutput = {};
      const lowerQuery = activeQuery.toLowerCase();
      
      if (lowerQuery.includes('reliance')) {
        mockAiOutput = {
          sentiment_score: 82,
          trend_direction: 'bullish',
          key_factors: [
            'Record expansions in retail margins and oil-to-chemicals (O2C) processing volumes.',
            'Aggressive capital structures funding nationwide 5G enterprise infrastructure rollout.',
            'Strong technical price-action trends trading clean above 200-day moving averages.'
          ],
          reasoning: 'Reliance Industries demonstrates very robust underlying operational strength with strong indicators across digital and traditional refining domains. Moving averages and volume aggregates suggest continued bullish accumulation patterns. However, monitor retail margin pressures carefully before allocating capital.'
        };
      } else if (lowerQuery.includes('tcs') || lowerQuery.includes('tata')) {
        mockAiOutput = {
          sentiment_score: 55,
          trend_direction: 'neutral',
          key_factors: [
            'Global budget tightening slowing down new enterprise cloud transition projects.',
            'Excellent operating cash flows and margin preservation policies.',
            'Consistent 4%+ dividend payout yields supporting price floor support.'
          ],
          reasoning: 'TCS is highly resilient but currently experiences cyclical sector headwinds due to conservative global IT capital expenditures. Structural margins remain intact, but short-term momentum flags range-bound consolidation.'
        };
      } else {
        mockAiOutput = {
          sentiment_score: 42,
          trend_direction: 'bearish',
          key_factors: [
            'Short-term technical death cross detected on standard volume momentum oscillators.',
            'Elevated competitive pressures from cheaper regional challenger brands.',
            'Recent news headlines showing substantial insider distribution activity.'
          ],
          reasoning: 'The asset displays elevated risk profiles with prominent technical signs of near-term weakness. Distribution flags indicate capital consolidation towards safer blue-chip alternatives.'
        };
      }

      setMessages(prev => [...prev, {
        id: String(Date.now() + 1),
        sender: 'ai',
        isWelcomeJson: true,
        data: mockAiOutput
      }]);
      setLoading(false);
    }, 1800);
  };

  const renderMessageItem = (msg) => {
    if (msg.sender === 'user') {
      return (
        <View key={msg.id} style={styles.userBubbleContainer}>
          <View style={styles.userBubble}>
            <Text style={styles.userBubbleText}>{msg.text}</Text>
          </View>
        </View>
      );
    }

    if (!msg.isWelcomeJson) {
      return (
        <View key={msg.id} style={styles.aiBubbleContainer}>
          <View style={styles.aiTextBubble}>
            <Text style={styles.aiText}>{msg.text}</Text>
          </View>
        </View>
      );
    }

    // Render detailed structured JSON layout
    const item = msg.data;
    const isBullish = item.trend_direction === 'bullish';
    const isBearish = item.trend_direction === 'bearish';
    const gaugeColor = isBullish ? AppThemeColors.primary : isBearish ? AppThemeColors.accent : '#FFD600';

    return (
      <View key={msg.id} style={styles.aiJSONCard}>
        {/* Sentiment Gauge Metric */}
        <View style={styles.jsonHeader}>
          <View style={styles.gaugeContainer}>
            <View style={[styles.gaugeCircle, { borderColor: gaugeColor }]}>
              <Text style={[styles.gaugeValue, { color: gaugeColor }]}>{item.sentiment_score}</Text>
              <Text style={styles.gaugeUnit}>PTS</Text>
            </View>
            <View style={styles.trendLabelBox}>
              <Text style={styles.trendTitle}>MOMENTUM VIBE</Text>
              <Text style={[styles.trendName, { color: gaugeColor }]}>
                {item.trend_direction.toUpperCase()}
              </Text>
            </View>
          </View>
        </View>

        {/* Key factors */}
        <View style={styles.factorsSection}>
          <Text style={styles.sectionHeading}>🎯 Key Pillars analyzed</Text>
          {item.key_factors.map((factor, i) => (
            <View key={i} style={styles.bulletRow}>
              <Text style={[styles.bulletPoint, { color: AppThemeColors.primary }]}>•</Text>
              <Text style={styles.bulletText}>{factor}</Text>
            </View>
          ))}
        </View>

        {/* Crisp reasoning */}
        <View style={styles.reasoningSection}>
          <Text style={styles.sectionHeading}>🔬 Research Summary & Reasoning</Text>
          <Text style={styles.reasoningBody}>{item.reasoning}</Text>
        </View>

        {/* Persistent Warning Banner */}
        <View style={styles.warningBanner}>
          <Text style={styles.warningText}>⚠️ Disclaimer: This is automated mathematical synthesis. Never rely on AI for capital placements.</Text>
        </View>
      </View>
    );
  };

  return (
    <KeyboardAvoidingView 
      style={styles.container} 
      behavior={Platform.OS === 'ios' ? 'padding' : undefined}
      keyboardVerticalOffset={Platform.OS === 'ios' ? 90 : 0}
    >
      <ScrollView 
        style={styles.chatScroll}
        contentContainerStyle={styles.scrollContent}
        ref={(ref) => { this.scrollView = ref; }}
        onContentSizeChange={() => this.scrollView?.scrollToEnd({ animated: true })}
      >
        {messages.map(renderMessageItem)}

        {/* Skeleton load state */}
        {loading && (
          <View style={styles.aiJSONCard}>
            <View style={styles.skeletonRow}>
              <ActivityIndicator size="small" color={AppThemeColors.primary} />
              <Text style={styles.skeletonText}>StockAI is dissecting real-time market order-books...</Text>
            </View>
            <View style={styles.skeletonLine} />
            <View style={[styles.skeletonLine, { width: '80%' }]} />
            <View style={[styles.skeletonLine, { width: '60%' }]} />
          </View>
        )}
      </ScrollView>

      {/* Input row */}
      <View style={styles.inputContainer}>
        <TextInput
          style={styles.input}
          placeholder="Ask: 'Explain RELIANCE outlook today?'"
          placeholderTextColor={AppThemeColors.grey}
          value={query}
          onChangeText={setQuery}
          editable={!loading}
        />
        <TouchableOpacity 
          style={[styles.sendButton, { backgroundColor: loading ? AppThemeColors.darkGrey : AppThemeColors.primary }]}
          onPress={handleSend}
          disabled={loading}
        >
          <Text style={styles.sendIcon}>➔</Text>
        </TouchableOpacity>
      </View>

      {/* Persistent Disclaimer statement */}
      <Text style={styles.footerDisclaimer}>
        All insights generated by artificial systems. No direct buy or sell brokerages provided.
      </Text>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: AppThemeColors.background,
  },
  chatScroll: {
    flex: 1,
  },
  scrollContent: {
    padding: 16,
    paddingBottom: 24
  },
  userBubbleContainer: {
    alignItems: 'flex-end',
    marginBottom: 16
  },
  userBubble: {
    backgroundColor: AppThemeColors.primary,
    borderRadius: 16,
    borderBottomRightRadius: 2,
    padding: 12,
    maxWidth: '80%'
  },
  userBubbleText: {
    color: '#0C0C0E',
    fontSize: 14,
    fontWeight: '600'
  },
  aiBubbleContainer: {
    alignItems: 'flex-start',
    marginBottom: 16
  },
  aiTextBubble: {
    backgroundColor: AppThemeColors.surface,
    borderWidth: 1,
    borderColor: AppThemeColors.border,
    borderRadius: 16,
    borderBottomLeftRadius: 2,
    padding: 14,
    maxWidth: '85%'
  },
  aiText: {
    color: AppThemeColors.text,
    fontSize: 14,
    lineHeight: 20
  },
  aiJSONCard: {
    backgroundColor: AppThemeColors.surface,
    borderWidth: 1,
    borderColor: AppThemeColors.border,
    borderRadius: 16,
    padding: 16,
    marginBottom: 16,
    maxWidth: '90%'
  },
  jsonHeader: {
    marginBottom: 16
  },
  gaugeContainer: {
    flexDirection: 'row',
    alignItems: 'center'
  },
  gaugeCircle: {
    width: 60,
    height: 60,
    borderRadius: 30,
    borderWidth: 4,
    justifyContent: 'center',
    alignItems: 'center',
    marginRight: 16
  },
  gaugeValue: {
    fontSize: 18,
    fontWeight: '800'
  },
  gaugeUnit: {
    fontSize: 8,
    fontWeight: '600',
    color: AppThemeColors.grey
  },
  trendLabelBox: {
    justifyContent: 'center'
  },
  trendTitle: {
    fontSize: 10,
    color: AppThemeColors.grey,
    fontWeight: '700',
    letterSpacing: 0.5
  },
  trendName: {
    fontSize: 18,
    fontWeight: '900',
    letterSpacing: 1,
    marginTop: 2
  },
  factorsSection: {
    marginBottom: 16,
    borderTopWidth: 1,
    borderTopColor: AppThemeColors.darkGrey,
    paddingTop: 12
  },
  sectionHeading: {
    fontSize: 13,
    fontWeight: '700',
    color: AppThemeColors.grey,
    marginBottom: 8,
    textTransform: 'uppercase'
  },
  bulletRow: {
    flexDirection: 'row',
    marginBottom: 8,
    paddingRight: 12
  },
  bulletPoint: {
    fontSize: 16,
    marginRight: 8,
    lineHeight: 18
  },
  bulletText: {
    fontSize: 13,
    color: AppThemeColors.text,
    lineHeight: 18,
    flex: 1
  },
  reasoningSection: {
    marginBottom: 16,
    borderTopWidth: 1,
    borderTopColor: AppThemeColors.darkGrey,
    paddingTop: 12
  },
  reasoningBody: {
    fontSize: 13,
    color: '#D0D0DB',
    lineHeight: 20
  },
  warningBanner: {
    backgroundColor: '#27100B',
    borderRadius: 8,
    padding: 10,
    borderWidth: 1,
    borderColor: '#731C08'
  },
  warningText: {
    color: '#FF6E40',
    fontSize: 10,
    lineHeight: 14,
    fontWeight: '600'
  },
  skeletonRow: {
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 12
  },
  skeletonText: {
    color: AppThemeColors.grey,
    fontSize: 12,
    marginLeft: 10,
    fontWeight: '500'
  },
  skeletonLine: {
    height: 10,
    backgroundColor: AppThemeColors.darkGrey,
    borderRadius: 4,
    marginBottom: 8,
    width: '100%'
  },
  inputContainer: {
    flexDirection: 'row',
    padding: 12,
    backgroundColor: AppThemeColors.surface,
    borderTopWidth: 1,
    borderTopColor: AppThemeColors.border,
    alignItems: 'center'
  },
  input: {
    flex: 1,
    height: 48,
    backgroundColor: AppThemeColors.background,
    borderWidth: 1,
    borderColor: AppThemeColors.border,
    borderRadius: 8,
    paddingHorizontal: 16,
    color: AppThemeColors.text,
    fontSize: 14
  },
  sendButton: {
    width: 48,
    height: 48,
    borderRadius: 8,
    marginLeft: 12,
    justifyContent: 'center',
    alignItems: 'center'
  },
  sendIcon: {
    fontSize: 18,
    color: '#0C0C0E',
    fontWeight: 'bold'
  },
  footerDisclaimer: {
    fontSize: 9,
    color: AppThemeColors.grey,
    textAlign: 'center',
    paddingVertical: 8,
    backgroundColor: AppThemeColors.surface,
    borderTopWidth: 1,
    borderTopColor: AppThemeColors.border
  }
});
