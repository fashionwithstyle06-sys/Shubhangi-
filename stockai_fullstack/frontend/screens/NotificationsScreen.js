import React, { useState } from 'react';
import { View, Text, StyleSheet, FlatList, TouchableOpacity } from 'react-native';
import { AppThemeColors } from '../App';

export default function NotificationsScreen() {
  const [filter, setFilter] = useState('all'); // all, instant_alert, weekly_digest
  const [notifications, setNotifications] = useState([
    {
      id: '1',
      title: '🚨 VOLATILITY BREAKOUT: INFY.NS',
      body: 'Infosys Limited traded within 3% of target metrics. Spot price: ₹1,422.00 (+3.12% in 60s). High institutional demand detected.',
      type: 'instant_alert',
      read: false,
      created_at: '10:30 AM'
    },
    {
      id: '2',
      title: '📰 BREAKING NEWS breakout: RELIANCE.NS',
      body: 'Regulatory alert match: "Reliance announces strategic cloud services partnership expansion with key infrastructure operators."',
      type: 'instant_alert',
      read: false,
      created_at: '9:45 AM'
    },
    {
      id: '3',
      title: '📊 Weekly Portfolio digest summary',
      body: 'Your watchlist targets: RELIANCE (₹2,465) is within 5% of your ₹2,600 target. Sentiment remains Bullish. Insiders accumulate support levels.',
      type: 'weekly_digest',
      read: true,
      created_at: 'Last Sunday'
    },
    {
      id: '4',
      title: '🚨 VOLATILITY EXHAUSTION: SBIN.NS',
      body: 'State Bank of India broke through regional pivots trading at ₹822.40 on massive morning volume breakouts.',
      type: 'instant_alert',
      read: true,
      created_at: 'Yesterday'
    }
  ]);

  const toggleReadStatus = (id) => {
    setNotifications(prev => 
      prev.map(item => item.id === id ? { ...item, read: true } : item)
    );
  };

  const filteredData = notifications.filter(item => {
    if (filter === 'all') return true;
    return item.type === filter;
  });

  const renderItem = ({ item }) => {
    return (
      <TouchableOpacity 
        style={[styles.card, { 
          borderColor: item.read ? AppThemeColors.border : AppThemeColors.primary,
          borderLeftWidth: item.read ? 1 : 4
        }]}
        onPress={() => toggleReadStatus(item.id)}
      >
        <View style={styles.cardHeader}>
          <Text style={[styles.typeText, { color: item.type === 'instant_alert' ? '#FF3D00' : AppThemeColors.primary }]}>
            {item.type === 'instant_alert' ? 'INSTANT ALERT' : 'WEEKLY DIGEST'}
          </Text>
          <Text style={styles.timeText}>{item.created_at}</Text>
        </View>
        <Text style={[styles.title, { fontWeight: item.read ? '600' : '800' }]}>{item.title}</Text>
        <Text style={styles.bodyText}>{item.body}</Text>
        {!item.read && (
          <View style={styles.unreadTag}>
            <Text style={styles.unreadText}>NEW</Text>
          </View>
        )}
      </TouchableOpacity>
    );
  };

  return (
    <View style={styles.container}>
      {/* Filter Row */}
      <View style={styles.filterRow}>
        <TouchableOpacity 
          style={[styles.filterBtn, filter === 'all' && styles.filterBtnActive]}
          onPress={() => setFilter('all')}
        >
          <Text style={[styles.filterBtnText, filter === 'all' && styles.filterBtnTextActive]}>ALL</Text>
        </TouchableOpacity>
        <TouchableOpacity 
          style={[styles.filterBtn, filter === 'instant_alert' && styles.filterBtnActive]}
          onPress={() => setFilter('instant_alert')}
        >
          <Text style={[styles.filterBtnText, filter === 'instant_alert' && styles.filterBtnTextActive]}>INSTANT ALERTS</Text>
        </TouchableOpacity>
        <TouchableOpacity 
          style={[styles.filterBtn, filter === 'weekly_digest' && styles.filterBtnActive]}
          onPress={() => setFilter('weekly_digest')}
        >
          <Text style={[styles.filterBtnText, filter === 'weekly_digest' && styles.filterBtnTextActive]}>WEEKLY DIGESTS</Text>
        </TouchableOpacity>
      </View>

      <FlatList
        data={filteredData}
        keyExtractor={item => item.id}
        renderItem={renderItem}
        contentContainerStyle={styles.listContainer}
        ListEmptyComponent={
          <View style={styles.emptyContainer}>
            <Text style={styles.emptyText}>No alerts archived under this segment.</Text>
          </View>
        }
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: AppThemeColors.background,
    padding: 16
  },
  filterRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    marginBottom: 20
  },
  filterBtn: {
    flex: 1,
    height: 38,
    backgroundColor: AppThemeColors.surface,
    borderWidth: 1,
    borderColor: AppThemeColors.border,
    borderRadius: 8,
    marginHorizontal: 3,
    justifyContent: 'center',
    alignItems: 'center'
  },
  filterBtnActive: {
    backgroundColor: '#1C2920',
    borderColor: AppThemeColors.primary
  },
  filterBtnText: {
    fontSize: 10,
    color: AppThemeColors.grey,
    fontWeight: '800',
    letterSpacing: 0.5
  },
  filterBtnTextActive: {
    color: AppThemeColors.primary
  },
  listContainer: {
    paddingBottom: 24
  },
  card: {
    backgroundColor: AppThemeColors.surface,
    borderWidth: 1,
    borderRadius: 12,
    padding: 16,
    marginBottom: 12,
    position: 'relative'
  },
  cardHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 8
  },
  typeText: {
    fontSize: 9,
    fontWeight: '900',
    letterSpacing: 0.5
  },
  timeText: {
    fontSize: 10,
    color: AppThemeColors.grey
  },
  title: {
    fontSize: 14,
    color: AppThemeColors.text,
    marginBottom: 6,
    lineHeight: 20
  },
  bodyText: {
    fontSize: 12,
    color: '#A2A2B2',
    lineHeight: 18
  },
  unreadTag: {
    position: 'absolute',
    bottom: 12,
    right: 12,
    backgroundColor: '#FF3D00',
    paddingHorizontal: 6,
    paddingVertical: 2,
    borderRadius: 4
  },
  unreadText: {
    color: '#FFF',
    fontSize: 7,
    fontWeight: '900'
  },
  emptyContainer: {
    padding: 40,
    alignItems: 'center'
  },
  emptyText: {
    color: AppThemeColors.grey,
    fontSize: 13,
    fontWeight: '500'
  }
});
