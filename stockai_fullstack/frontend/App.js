import React, { useState, useEffect } from 'react';
import { View, Text, StyleSheet, Modal, TouchableOpacity, ScrollView, SafeAreaView, ActivityIndicator } from 'react-native';
import { NavigationContainer, DarkTheme } from '@react-navigation/native';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { createNativeStackNavigator } from '@react-navigation/native-stack';

// Firebase Configurations Mock/Real setup
// import { initializeApp } from "firebase/app";
// import { getAuth, signInWithEmailAndPassword } from "firebase/auth";

import DashboardScreen from './screens/DashboardScreen';
import AIChatScreen from './screens/AIChatScreen';
import StockDetailScreen from './screens/StockDetailScreen';
import NotificationsScreen from './screens/NotificationsScreen';

const Tab = createBottomTabNavigator();
const Stack = createNativeStackNavigator();

// App theme colors consistent with modern luxury dark mode
export const AppThemeColors = {
  background: '#121214',
  surface: '#1A1A1E',
  border: '#2C2C35',
  primary: '#00E676', // Bright Neon Green
  text: '#F5F5FA',
  accent: '#FF3D00', // Bright Red for downward trends
  grey: '#8E8E9F',
  darkGrey: '#25252D'
};

function BottomTabs() {
  return (
    <Tab.Navigator
      screenOptions={{
        headerStyle: {
          backgroundColor: AppThemeColors.surface,
          borderBottomColor: AppThemeColors.border,
          borderBottomWidth: 1,
        },
        headerTitleStyle: {
          color: AppThemeColors.text,
          fontWeight: '700',
        },
        tabBarStyle: {
          backgroundColor: AppThemeColors.surface,
          borderTopColor: AppThemeColors.border,
          borderTopWidth: 1,
          height: 60,
          paddingBottom: 8,
          paddingTop: 8
        },
        tabBarActiveTintColor: AppThemeColors.primary,
        tabBarInactiveTintColor: AppThemeColors.grey,
      }}
    >
      <Tab.Screen 
        name="Dashboard" 
        component={DashboardScreen} 
        options={{
          title: 'StockAI',
          tabBarLabel: 'Home'
        }}
      />
      <Tab.Screen 
        name="AIChat" 
        component={AIChatScreen} 
        options={{
          title: 'AI Assistant',
          tabBarLabel: 'AI Chat'
        }}
      />
      <Tab.Screen 
        name="Notifications" 
        component={NotificationsScreen} 
        options={{
          title: 'Alerts',
          tabBarLabel: 'Alerts'
        }}
      />
    </Tab.Navigator>
  );
}

export default function App() {
  const [disclaimerAccepted, setDisclaimerAccepted] = useState(false);
  const [isLoading, setIsLoading] = useState(true);

  // Simulate reading preferences
  useEffect(() => {
    setTimeout(() => {
      setIsLoading(false);
    }, 1500);
  }, []);

  if (isLoading) {
    return (
      <View style={[styles.center, { backgroundColor: AppThemeColors.background }]}>
        <ActivityIndicator size="large" color={AppThemeColors.primary} />
        <Text style={[styles.loadingText, { color: AppThemeColors.grey }]}>Initializing StockAI...</Text>
      </View>
    );
  }

  return (
    <NavigationContainer theme={DarkTheme}>
      {/* Disclaimer onboarding modal */}
      <Modal
        visible={!disclaimerAccepted}
        animationType="slide"
        transparent={true}
      >
        <SafeAreaView style={styles.modalContainer}>
          <View style={styles.disclaimerBox}>
            <Text style={styles.disclaimerHeader}>⚠️ REGULATORY & RISK NOTICE</Text>
            <ScrollView style={styles.disclaimerScroll} showsVerticalScrollIndicator={true}>
              <Text style={styles.disclaimerText}>
                Please read this carefully before trading or using the StockAI Assistant platform.
                {"\n\n"}
                1. NO FINANCIAL ADVICE
                StockAI Assistant provides automated quantitative analytics, sentiment indexes, and natural language synthesis. All generated material or conversational intelligence is for EDUCATIONAL and RESEARCH purposes only. It is NOT investment advice or a direct solicitation to buy, sell, or hold any financial instrument.
                {"\n\n"}
                2. MARKET RISKS
                Exchange trading carries extremely high risk. Asset values fluctuate rapidly based on unpredictable global news breakouts and macro factors. Historically validated statistics do not secure future trading returns. You may lose all deposited capital.
                {"\n\n"}
                3. INDIA SEBI REGULATIONS
                This software is NOT registered with the Securities and Exchange Board of India (SEBI) as an investment advisor or research entity. Always consult a licensed, authorized SEBI registered advisor before executing trading orders.
                {"\n\n"}
                4. API LIMITS & FALLBACKS
                Quantitative feeds and news indexes are aggregated from external providers. Temporary data outages, latency, or API unavailability may occur. StockAI inherits no responsibility for live trading losses resulting from network discrepancies.
              </Text>
            </ScrollView>
            <TouchableOpacity 
              style={styles.acceptButton}
              onPress={() => setDisclaimerAccepted(true)}
            >
              <Text style={styles.acceptButtonText}>I ACCEPT & UNDERSTAND THE RISKS</Text>
            </TouchableOpacity>
          </View>
        </SafeAreaView>
      </Modal>

      <Stack.Navigator screenOptions={{ headerShown: false }}>
        <Stack.Screen name="MainTabs" component={BottomTabs} />
        <Stack.Screen 
          name="StockDetail" 
          component={StockDetailScreen} 
          options={{
            headerShown: true,
            headerStyle: { backgroundColor: AppThemeColors.surface },
            headerTintColor: AppThemeColors.text,
            title: "Analysis & Metrics"
          }}
        />
      </Stack.Navigator>
    </NavigationContainer>
  );
}

const styles = StyleSheet.create({
  center: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  loadingText: {
    marginTop: 12,
    fontSize: 14,
    fontWeight: '500'
  },
  modalContainer: {
    flex: 1,
    backgroundColor: 'rgba(10, 10, 12, 0.95)',
    justifyContent: 'center',
    padding: 20,
  },
  disclaimerBox: {
    backgroundColor: '#1E1E24',
    borderRadius: 16,
    padding: 24,
    maxHeight: '85%',
    borderWidth: 1,
    borderColor: '#3A3A45',
    shadowColor: '#00E676',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.1,
    shadowRadius: 12,
    elevation: 10
  },
  disclaimerHeader: {
    fontSize: 18,
    fontWeight: '800',
    color: '#FF3D00',
    marginBottom: 16,
    letterSpacing: 0.5,
    textAlign: 'center'
  },
  disclaimerScroll: {
    marginBottom: 24,
    backgroundColor: '#15151B',
    borderRadius: 8,
    padding: 12,
    borderWidth: 1,
    borderColor: '#25252D'
  },
  disclaimerText: {
    fontSize: 13,
    color: '#B0B0C3',
    lineHeight: 18,
  },
  acceptButton: {
    backgroundColor: '#00E676',
    borderRadius: 8,
    paddingVertical: 14,
    alignItems: 'center',
  },
  acceptButtonText: {
    color: '#0C0C0E',
    fontSize: 14,
    fontWeight: '800',
    letterSpacing: 1,
  }
});
