import React, { useState, useEffect } from 'react';
import { View, Text, StyleSheet, FlatList, TouchableOpacity, RefreshControl } from 'react-native';
import { AppThemeColors } from '../App';

export default function DashboardScreen({ navigation }) {
  const [unreadCount, setUnreadCount] = useState(3);
  const [refreshing, setRefreshing] = useState(false);
  const [watchlist, setWatchlist] = useState([
    { id: '1', ticker: 'RELIANCE.NS', name: 'Reliance Industries', price: 2465.30, change: 1.45, sentiment: 78 },
    { id: '2', ticker: 'TCS.NS', name: 'Tata Consultancy Services', price: 3845.10, change: -0.85, sentiment: 62 },
    { id: '3', ticker: 'INFY.NS', name: 'Infosys Limited', price: 1422.00, change: 3.12, sentiment: 91 },
    { id: '4', ticker: 'HDFCBANK.NS', name: 'HDFC Bank Ltd', price: 1578.50, change: -1.20, sentiment: 45 },
    { id: '5', ticker: 'SBIN.NS', name: 'State Bank of India', price: 822.40, change: 2.15, sentiment: 84 },
  ]);

  const onRefresh = () => {
    setRefreshing(true);
    // Simulate API Refresh
    setTimeout(() => {
      setRefreshing(false);
    }, 1200);
  };

  const renderWatchItem = ({ item }) => {
    const isPositive = item.change >= 0;
    
    return (
      <TouchableOpacity 
        style={styles.card}
        onPress={() => navigation.navigate('StockDetail', { ticker: item.ticker, name: item.name })}
      >
        <View style={styles.cardHeader}>
          <View>
            <Text style={styles.tickerText}>{item.ticker}</Text>
            <Text style={styles.companyName}>{item.name}</Text>
          </View>
          <View style={styles.priceContainer}>
            <Text style={styles.priceText}>₹{item.price.toFixed(2)}</Text>
            <Text style={[styles.changeText, { color: isPositive ? AppThemeColors.primary : AppThemeColors.accent }]}>
              {isPositive ? '+' : ''}{item.change.toFixed(2)}%
            </Text>
          </View>
        </View>

        {/* Sentiment score bar */}
        <View style={styles.sentimentSection}>
          <View style={styles.sentimentLabelContainer}>
            <Text style={styles.sentimentLabel}>AI Sentiment Metrics</Text>
            <Text style={[styles.sentimentValText, { 
              color: item.sentiment >= 75 ? AppThemeColors.primary : item.sentiment <= 45 ? AppThemeColors.accent : '#FFD600'
            }]}>{item.sentiment}% {item.sentiment >= 75 ? 'Bullish' : item.sentiment <= 45 ? 'Bearish' : 'Neutral'}</Text>
          </View>
          <View style={styles.sentimentTrack}>
            <View style={[styles.sentimentFill, { 
              width: `${item.sentiment}%`,
              backgroundColor: item.sentiment >= 75 ? AppThemeColors.primary : item.sentiment <= 45 ? AppThemeColors.accent : '#FFD600'
            }]} />
          </View>
        </View>
      </TouchableOpacity>
    );
  };

  return (
    <View style={styles.container}>
      {/* Top action bar */}
      <View style={styles.header}>
        <View>
          <Text style={styles.welcomeText}>Welcome Trader,</Text>
          <Text style={styles.marketStateText}>🟢 NSE India Live Market (9:15a - 3:30p IST)</Text>
        </View>
        <TouchableOpacity 
          style={styles.bellButton}
          onPress={() => navigation.navigate('Notifications')}
        >
          <Text style={styles.bellIcon}>🔔</Text>
          {unreadCount > 0 && (
            <View style={styles.badge}>
              <Text style={styles.badgeText}>{unreadCount}</Text>
            </View>
          )}
        </TouchableOpacity>
      </View>

      <Text style={styles.sectionTitle}>My Core Watchlist</Text>
      
      <FlatList
        data={watchlist}
        keyExtractor={(item) => item.id}
        renderItem={renderWatchItem}
        contentContainerStyle={styles.listContainer}
        refreshControl={
          <RefreshControl refreshing={refreshing} onRefresh={onRefresh} tintColor={AppThemeColors.primary} />
        }
      />

      {/* Floating AI Chat button */}
      <TouchableOpacity 
        style={styles.fab}
        onPress={() => navigation.navigate('AIChat')}
      >
        <Text style={styles.fabIcon}>💬</Text>
      </TouchableOpacity>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: AppThemeColors.background,
    padding: 16,
  },
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 24,
    marginTop: 8
  },
  welcomeText: {
    fontSize: 22,
    fontWeight: '800',
    color: AppThemeColors.text
  },
  marketStateText: {
    fontSize: 12,
    color: '#00E676',
    marginTop: 4,
    fontWeight: '600'
  },
  bellButton: {
    width: 44,
    height: 44,
    backgroundColor: AppThemeColors.surface,
    borderRadius: 22,
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 1,
    borderColor: AppThemeColors.border
  },
  bellIcon: {
    fontSize: 20
  },
  badge: {
    position: 'absolute',
    top: -2,
    right: -2,
    backgroundColor: '#FF3D00',
    width: 18,
    height: 18,
    borderRadius: 9,
    justifyContent: 'center',
    alignItems: 'center'
  },
  badgeText: {
    color: '#FFF',
    fontSize: 10,
    fontWeight: '800'
  },
  sectionTitle: {
    fontSize: 16,
    fontWeight: '700',
    color: AppThemeColors.grey,
    textTransform: 'uppercase',
    letterSpacing: 0.5,
    marginBottom: 12
  },
  listContainer: {
    paddingBottom: 80
  },
  card: {
    backgroundColor: AppThemeColors.surface,
    borderWidth: 1,
    borderColor: AppThemeColors.border,
    borderRadius: 12,
    padding: 16,
    marginBottom: 12
  },
  cardHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    marginBottom: 12
  },
  tickerText: {
    fontSize: 16,
    fontWeight: '800',
    color: AppThemeColors.text
  },
  companyName: {
    fontSize: 12,
    color: AppThemeColors.grey,
    marginTop: 2
  },
  priceContainer: {
    alignItems: 'flex-end'
  },
  priceText: {
    fontSize: 16,
    fontWeight: '800',
    color: AppThemeColors.text
  },
  changeText: {
    fontSize: 13,
    fontWeight: '700',
    marginTop: 2
  },
  sentimentSection: {
    marginTop: 8,
    borderTopWidth: 1,
    borderTopColor: AppThemeColors.darkGrey,
    paddingTop: 12
  },
  sentimentLabelContainer: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    marginBottom: 6
  },
  sentimentLabel: {
    fontSize: 12,
    color: AppThemeColors.grey,
    fontWeight: '500'
  },
  sentimentValText: {
    fontSize: 12,
    fontWeight: '700'
  },
  sentimentTrack: {
    height: 6,
    backgroundColor: AppThemeColors.darkGrey,
    borderRadius: 3,
    overflow: 'hidden'
  },
  sentimentFill: {
    height: '100%',
    borderRadius: 3
  },
  fab: {
    position: 'absolute',
    bottom: 24,
    right: 24,
    backgroundColor: AppThemeColors.primary,
    width: 56,
    height: 56,
    borderRadius: 28,
    justifyContent: 'center',
    alignItems: 'center',
    shadowColor: AppThemeColors.primary,
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.3,
    shadowRadius: 8,
    elevation: 8,
  },
  fabIcon: {
    fontSize: 26,
    color: '#0C0C0E'
  }
});
