import React, { useState } from 'react';
import { View, Text, StyleSheet, ScrollView, TouchableOpacity, Switch, TextInput, Modal } from 'react-native';
import { AppThemeColors } from '../App';

export default function StockDetailScreen({ route }) {
  const { ticker, name } = route.params || { ticker: 'RELIANCE.NS', name: 'Reliance Industries' };
  const [alertEnabled, setAlertEnabled] = useState(true);
  const [priceTarget, setPriceTarget] = useState('2600.00');
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [tempTarget, setTempTarget] = useState(priceTarget);
  
  const newsList = [
    { id: 1, source: 'Economic Times', title: 'Reliance Retail steps up global tech partnership plans.', time: '2 hours ago', sentiment: 'Bullish' },
    { id: 2, source: 'LiveMint', title: 'O2C segment showing robust capacity utilization gains.', time: '5 hours ago', sentiment: 'Bullish' },
    { id: 3, source: 'Business Standard', title: 'Technical analysis indicators identify key support blocks at ₹2410.', time: '1 day ago', sentiment: 'Neutral' },
  ];

  const handleSaveTarget = () => {
    setPriceTarget(tempTarget);
    setIsModalVisible(false);
  };

  return (
    <ScrollView style={styles.container}>
      {/* Ticker Info */}
      <View style={styles.infoSection}>
        <View style={styles.headerRow}>
          <Text style={styles.ticker}>{ticker}</Text>
          <Text style={styles.price}>₹2,465.30</Text>
        </View>
        <View style={styles.headerRow}>
          <Text style={styles.name}>{name}</Text>
          <Text style={styles.change}>+₹35.30 (+1.45%) Live</Text>
        </View>
      </View>

      {/* Stylized custom SVG-based line chart placeholder for bullet-proof render of the 30-day closing trends */}
      <View style={styles.chartCard}>
        <Text style={styles.chartTitle}>30-Day Historical Trend Analysis</Text>
        
        {/* Mock Chart Area */}
        <View style={styles.chartArea}>
          {/* Simple minimalist bar mock */}
          <View style={styles.barsContainer}>
            <View style={[styles.bar, { height: '30%' }]} />
            <View style={[styles.bar, { height: '38%' }]} />
            <View style={[styles.bar, { height: '42%' }]} />
            <View style={[styles.bar, { height: '36%' }]} />
            <View style={[styles.bar, { height: '48%' }]} />
            <View style={[styles.bar, { height: '55%' }]} />
            <View style={[styles.bar, { height: '58%' }]} />
            <View style={[styles.bar, { height: '64%' }]} />
            <View style={[styles.bar, { height: '70%', backgroundColor: AppThemeColors.primary }]} />
          </View>
          <View style={styles.chartAxisLine} />
          <View style={styles.axisLabelsRow}>
            <Text style={styles.axisLabel}>May 05</Text>
            <Text style={styles.axisLabel}>May 15</Text>
            <Text style={styles.axisLabel}>May 25</Text>
            <Text style={styles.axisLabel}>June 04</Text>
          </View>
        </View>
      </View>

      {/* Control Actions / Watchlist configuration */}
      <View style={styles.actionsCard}>
        <Text style={styles.cardHeader}>ALERTS & ALIGNMENTS</Text>
        
        <View style={styles.actionRow}>
          <View>
            <Text style={styles.actionLabel}>Real-Time Alerts Enabled</Text>
            <Text style={styles.actionSubtext}>Receive immediate Firebase push notifications</Text>
          </View>
          <Switch
            trackColor={{ false: '#3A3A45', true: '#1B5E20' }}
            thumbColor={alertEnabled ? AppThemeColors.primary : '#8E8E9F'}
            value={alertEnabled}
            onValueChange={setAlertEnabled}
          />
        </View>

        <View style={[styles.actionRow, { borderTopWidth: 1, borderTopColor: AppThemeColors.darkGrey, paddingTop: 16 }]}>
          <View>
            <Text style={styles.actionLabel}>Aligned Price Target</Text>
            <Text style={styles.actionSubtext}>Target Target Price: <Text style={{ color: AppThemeColors.primary, fontWeight: '700' }}>₹{priceTarget}</Text></Text>
          </View>
          <TouchableOpacity 
            style={styles.targetButton}
            onPress={() => {
              setTempTarget(priceTarget);
              setIsModalVisible(true);
            }}
          >
            <Text style={styles.targetBtnText}>CONVERT</Text>
          </TouchableOpacity>
        </View>
      </View>

      {/* Latest News Feed */}
      <View style={styles.newsSection}>
        <Text style={styles.sectionTitle}>Google & Local News Sentiment Feed</Text>
        {newsList.map((news) => (
          <View key={news.id} style={styles.newsItem}>
            <View style={styles.newsMeta}>
              <Text style={styles.newsSource}>{news.source}</Text>
              <View style={[styles.badge, { 
                backgroundColor: news.sentiment === 'Bullish' ? '#1B5E20' : news.sentiment === 'Bearish' ? '#7f1d1d' : '#2D2D35' 
              }]}>
                <Text style={[styles.badgeText, { 
                  color: news.sentiment === 'Bullish' ? AppThemeColors.primary : news.sentiment === 'Bearish' ? '#EF4444' : AppThemeColors.text 
                }]}>{news.sentiment}</Text>
              </View>
            </View>
            <Text style={styles.newsHeadline}>{news.title}</Text>
            <Text style={styles.newsTime}>{news.time}</Text>
          </View>
        ))}
      </View>

      {/* Price Target Modal Editor */}
      <Modal
        visible={isModalVisible}
        transparent={true}
        animationType="fade"
      >
        <View style={styles.modalBg}>
          <View style={styles.modalContent}>
            <Text style={styles.modalTitle}>Set Target Price: {ticker}</Text>
            <TextInput
              style={styles.modalInput}
              keyboardType="numeric"
              value={tempTarget}
              onChangeText={setTempTarget}
            />
            <View style={styles.modalButtons}>
              <TouchableOpacity 
                style={[styles.modalBtn, { backgroundColor: AppThemeColors.darkGrey }]}
                onPress={() => setIsModalVisible(false)}
              >
                <Text style={[styles.modalBtnText, { color: AppThemeColors.grey }]}>CANCEL</Text>
              </TouchableOpacity>
              <TouchableOpacity 
                style={[styles.modalBtn, { backgroundColor: AppThemeColors.primary }]}
                onPress={handleSaveTarget}
              >
                <Text style={[styles.modalBtnText, { color: '#000' }]}>SAVE</Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: AppThemeColors.background,
    padding: 16
  },
  infoSection: {
    marginBottom: 20,
    backgroundColor: AppThemeColors.surface,
    padding: 16,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: AppThemeColors.border
  },
  headerRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'baseline'
  },
  ticker: {
    fontSize: 24,
    fontWeight: '900',
    color: AppThemeColors.text
  },
  price: {
    fontSize: 24,
    fontWeight: '900',
    color: AppThemeColors.text
  },
  name: {
    fontSize: 13,
    color: AppThemeColors.grey,
    marginTop: 4
  },
  change: {
    fontSize: 13,
    color: '#00E676',
    fontWeight: '700',
    marginTop: 4
  },
  chartCard: {
    backgroundColor: AppThemeColors.surface,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: AppThemeColors.border,
    padding: 16,
    marginBottom: 20
  },
  chartTitle: {
    fontSize: 12,
    fontWeight: '700',
    color: AppThemeColors.grey,
    marginBottom: 16,
    textTransform: 'uppercase'
  },
  chartArea: {
    height: 180,
    justifyContent: 'flex-end',
    paddingTop: 10
  },
  barsContainer: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'flex-end',
    height: 120,
    paddingHorizontal: 8
  },
  bar: {
    width: 20,
    backgroundColor: '#3A3A45',
    borderRadius: 4
  },
  chartAxisLine: {
    height: 1,
    backgroundColor: AppThemeColors.border,
    marginVertical: 8
  },
  axisLabelsRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    paddingHorizontal: 4
  },
  axisLabel: {
    fontSize: 10,
    color: AppThemeColors.grey,
    fontWeight: '500'
  },
  actionsCard: {
    backgroundColor: AppThemeColors.surface,
    borderWidth: 1,
    borderColor: AppThemeColors.border,
    borderRadius: 12,
    padding: 16,
    marginBottom: 20
  },
  cardHeader: {
    fontSize: 12,
    fontWeight: '700',
    color: AppThemeColors.grey,
    marginBottom: 16
  },
  actionRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 16
  },
  actionLabel: {
    fontSize: 14,
    fontWeight: '700',
    color: AppThemeColors.text
  },
  actionSubtext: {
    fontSize: 11,
    color: AppThemeColors.grey,
    marginTop: 4
  },
  targetButton: {
    backgroundColor: '#282830',
    borderWidth: 1,
    borderColor: AppThemeColors.border,
    paddingHorizontal: 16,
    paddingVertical: 8,
    borderRadius: 8
  },
  targetBtnText: {
    color: AppThemeColors.primary,
    fontSize: 12,
    fontWeight: '800'
  },
  newsSection: {
    marginBottom: 32
  },
  sectionTitle: {
    fontSize: 14,
    fontWeight: '700',
    color: AppThemeColors.grey,
    textTransform: 'uppercase',
    letterSpacing: 0.5,
    marginBottom: 12
  },
  newsItem: {
    backgroundColor: AppThemeColors.surface,
    borderWidth: 1,
    borderColor: AppThemeColors.border,
    borderRadius: 12,
    padding: 14,
    marginBottom: 10
  },
  newsMeta: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 8
  },
  newsSource: {
    fontSize: 10,
    color: AppThemeColors.primary,
    fontWeight: '700'
  },
  badge: {
    paddingHorizontal: 8,
    paddingVertical: 2,
    borderRadius: 4
  },
  badgeText: {
    fontSize: 10,
    fontWeight: '700'
  },
  newsHeadline: {
    fontSize: 14,
    fontWeight: '700',
    color: AppThemeColors.text,
    lineHeight: 20,
    marginBottom: 6
  },
  newsTime: {
    fontSize: 10,
    color: AppThemeColors.grey
  },
  modalBg: {
    flex: 1,
    backgroundColor: 'rgba(0,0,0,0.8)',
    justifyContent: 'center',
    alignItems: 'center',
    padding: 20
  },
  modalContent: {
    backgroundColor: '#1E1E24',
    borderRadius: 12,
    borderWidth: 1,
    borderColor: AppThemeColors.border,
    padding: 24,
    width: '100%',
    maxWidth: 320
  },
  modalTitle: {
    fontSize: 16,
    fontWeight: '800',
    color: AppThemeColors.text,
    marginBottom: 16,
    textAlign: 'center'
  },
  modalInput: {
    backgroundColor: '#14141A',
    borderColor: AppThemeColors.border,
    borderWidth: 1,
    borderRadius: 8,
    height: 48,
    color: AppThemeColors.text,
    textAlign: 'center',
    fontSize: 18,
    fontWeight: '700',
    marginBottom: 20
  },
  modalButtons: {
    flexDirection: 'row',
    justifyContent: 'space-between'
  },
  modalBtn: {
    flex: 1,
    height: 44,
    borderRadius: 8,
    justifyContent: 'center',
    alignItems: 'center',
    marginHorizontal: 6
  },
  modalBtnText: {
    fontSize: 12,
    fontWeight: '800'
  }
});
