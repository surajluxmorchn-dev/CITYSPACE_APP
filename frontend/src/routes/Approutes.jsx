import { LocationProvider } from "../user/components/home/LocationContext";
import { Navigate, Outlet, Route, Routes, useLocation } from "react-router-dom";
import ScrollToTop from "../user/components/common/ScrollToTop";
import { ToastContainer } from "react-toastify";
import "react-toastify/dist/ReactToastify.css";

import Home from "../user/components/home/Homepage";
import Navbar from "../user/components/home/Navbar";
import FavoritesPage from "../user/components/home/FavoritesPage";
import Page from "../user/components/home/Page";
import ActivityPage from "../user/components/activity/ActivityPage/ActivityPage";
import ActivityDetailPage from "../user/components/activity/ActivityDetailPage/ActivityDetailPage";
import ActivityBookingPage from "../user/components/activity/ActivityBookingPage/ActivityBookingPage";
import ActivityCategoryPage from "../user/components/activity/ActivityCategoryPage/ActivityCategoryPage";
import ActivityConfirmationPage from "../user/components/activity/ActivityConfirmationPage/ActivityConfirmationPage";
import ActivityHeroSlider from "../user/components/activity/ActivityHeroSlider/ActivityHeroSlider";
import AllActivities from "../user/components/activity/AllActivities/AllActivities";
import ExploreActivities from "../user/components/activity/ExploreActivities/ExploreActivities";
import Signin from "../user/components/login/Signin";
import Signup from "../user/components/login/Signup";
import ForgotPasswordContent from "../user/components/login/ForgotPasswordContent";
import LegalPage from "../user/components/legal/LegalPage";
import Diningexperience from "../user/components/dinning/Diningexperience";
import Diningdetail from "../user/components/dinning/Diningdetail";
import DiningBooking from "../user/components/dinning/DiningBooking";
import DiningHeroSlider from "../user/components/dinning/DiningHeroSlider";

import Eventscreen from "../user/components/events/Eventscreen";
import Eventdetails from "../user/components/events/Eventdetail";
import EventBookingPage from "../user/components/events/EventBookingPage";
import EventBooking from "../user/components/events/EventBooking";
import BookingPage from "../user/components/events/BookingPage";
import FeaturedMusicEvents from "../user/components/events/FeaturedMusicEvents";
import FeaturedConferenceEvents from "../user/components/events/FeaturedConferenceEvents";
import FeaturedFitnessEvents from "../user/components/events/FeaturedFitnessEvents";
import FeaturedScreeningEvents from "../user/components/events/FeaturedScreeningEvents";
import FeaturedMixerEvents from "../user/components/events/FeaturedMixerEvents";
import FeaturedFoodEvents from "../user/components/events/FeaturedFoodEvents";
import FeaturedNightlifeEvents from "../user/components/events/FeaturedNightlifeEvents";
import FeaturedComedyEvents from "../user/components/events/FeaturedComedyEvents";
import FeaturedSportsEvents from "../user/components/events/FeaturedSportsEvents";
import FeaturedTheatreEvents from "../user/components/events/FeaturedTheatreEvents";
import FeaturedPerformanceEvents from "../user/components/events/FeaturedPerformanceEvents";
import FeaturedFairsEvents from "../user/components/events/FeaturedFairsEvents";
import FeaturedOpenMicsEvents from "../user/components/events/FeaturedOpenMicsEvents";
import TopNavaratriEvents from "../user/components/events/TopNavaratriEvents";
import NearbyVenuesDetail from "../user/components/events/NearbyVenuesDetail";
import AllEventsPage from "../user/components/events/AllEventsPage";
import AllEventsSection from "../user/components/events/AllEventsSection";
import ExploreEventsCircleLayout from "../user/components/events/ExploreEventsCircleLayout";
import EventHeroBanner from "../user/components/events/EventHeroBanner";
import ArtistDetail from "../user/components/events/ArtistDetail";
import BookingSummary from "../user/components/events/BookingSummary";
import PaymentPage from "../user/components/events/PaymentPage";
import ConfirmationPage from "../user/components/events/ConfirmationPage";
import CancellationPage from "../user/components/events/CancellationPage";
import MyBookingsPage from "../user/components/events/MyBookingsPage";

import Store from "../user/components/store/Store";
import StoreDetail from "../user/components/store/StoreDetail";
import CategoryList from "../user/components/store/CategoryList";
import SearchResults from "../user/components/store/SearchResults";
import Checkout from "../user/components/store/Checkout";

import Playscreen from "../user/components/play/Playscreen";
import PlayVenuesPage from "../user/components/play/Venue/PlayVenuesPage";
import PlayVenueDetail from "../user/components/play/Venue/PlayVenueDetail";
import PlayVenueReviewsPage from "../user/components/play/Venue/PlayVenueReviewsPage";
import PlayBookingPage from "../user/components/play/PlayBookingPage";
import PlayPaymentPage from "../user/components/play/PaymentPage";
import PlayConfirmationPage from "../user/components/play/ConfirmationPage";
import ExploreSports from "../user/components/play/ExploreSports/ExploreSports";
import SportingEventDetail from "../user/components/play/SportingEventDetail";
import SportingEventTicketSelect from "../user/components/play/SportingEventTicketSelect";
import SportingEventInvoice from "../user/components/play/SportingEventInvoice";
import MainPaymentPage from "../user/components/payment/PaymentPage";

import UserProfile from "../user/components/profile/UserProfile";
import Footer from "../user/components/home/Footer";
import SettingsPage from "../user/components/Settingpage/Settingspage/Settingspage";
import { SettingsProvider } from "../user/components/Settingpage/Context/Settingcontext";
import AboutCitySpace from "../user/components/Settingpage/AboutCitySpace/AboutCitySpace";
import TermsConditions from "../user/components/Settingpage/TermsConditions/TermsConditions";
import TransactionHistory from "../user/components/Settingpage/TransactionHistory/TransactionHistory";
import RefundDetails from "../user/components/Settingpage/RefundDetails/RefundDetails";
import ContactSupport from "../user/components/Settingpage/ContactSupport/ContactSupport";
import HelpCenter from "../user/components/Settingpage/HelpCenter/HelpCenter";
import ReviewBookings from "../user/components/Settingpage/ReviewBookings/ReviewBookings";

function RouteNavbar() {
  const { pathname } = useLocation();
  const isVendorOrAuth = 
    pathname.startsWith("/admin") ||
    pathname.startsWith("/vendor") ||
    pathname.startsWith("/login") || 
    pathname.startsWith("/vendor-onboarding") || 
    pathname.startsWith("/dashboard") || 
    pathname.startsWith("/withdrawal") || 
    pathname.startsWith("/help-center") || 
    pathname.startsWith("/vendor-payment") || 
    pathname.startsWith("/pending-payment") || 
    pathname.startsWith("/refunds-payment") || 
    pathname.startsWith("/payment-history") || 
    pathname.startsWith("/payment-settlement") || 
    pathname === "/login" ||
    pathname === "/signin" || 
    pathname === "/signup" ||
    pathname === "/forgot-password" ||
    pathname === "/reset-password" ||
    pathname === "/terms-of-service" ||
    pathname === "/privacy-policy";
  return isVendorOrAuth ? null : <Navbar />;
}

function ActivityLayout() {
  return (
    <>
      <Outlet />
      <Footer />
    </>
  );
}

function EventLayout() {
  return (
    <>
      <Outlet />
      <Footer />
    </>
  );
}

function ProfileSettingsRoute() {
  let user = null;
  try {
    user = JSON.parse(localStorage.getItem('cityspace_user') || 'null');
  } catch (error) {
    console.error('Unable to read the signed-in user:', error);
  }

  if (!user?.token) return <Navigate to="/signin" replace />;

  return <UserProfile />;
}

export default function AppRoutes() {
  return (
    <LocationProvider>
      <ScrollToTop />
      <RouteNavbar />
      <Routes>
        {/* User Home & Auth */}
        <Route path="/" element={<Navigate to="/home" replace />} />
        <Route path="/home" element={<Home />} />
        <Route path="/favorites" element={<FavoritesPage />} />
        <Route path="/signin" element={<Signin />} />
        <Route path="/login" element={<Signin />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/register" element={<Signup />} />
        <Route path="/forgot-password" element={<Signin initialShowForgotPassword={true} />} />
        <Route path="/reset-password" element={<ForgotPasswordContent />} />
        <Route path="/forgot-password-content" element={<ForgotPasswordContent />} />
        <Route path="/terms-of-service" element={<LegalPage type="terms" />} />
        <Route path="/terms" element={<LegalPage type="terms" />} />
        <Route path="/privacy-policy" element={<LegalPage type="privacy" />} />
        <Route path="/privacy" element={<LegalPage type="privacy" />} />
        <Route path="/cookies" element={<LegalPage type="cookies" />} />

        {/* User Profile & Settings */}
        <Route path="/profile" element={<ProfileSettingsRoute />} />
        <Route path="/profile/settings" element={<ProfileSettingsRoute />} />
        <Route path="/settings" element={<SettingsProvider><SettingsPage /></SettingsProvider>} />
        <Route path="/about-cityspace" element={<AboutCitySpace />} />
        <Route path="/terms-conditions" element={<TermsConditions />} />
        <Route path="/transaction-history" element={<TransactionHistory />} />
        <Route path="/refund-details" element={<RefundDetails />} />
        <Route path="/contact-support" element={<ContactSupport />} />
        <Route path="/review-bookings" element={<ReviewBookings />} />

        {/* Activities Routes */}
        <Route element={<ActivityLayout />}>
          <Route path="/activities" element={<ActivityPage />} />
          <Route path="/activity" element={<ActivityPage />} />
          <Route path="/activities/my-bookings" element={<MyBookingsPage bookingType="activity" />} />
          <Route path="/activities/detail/:id" element={<ActivityDetailPage />} />
          <Route path="/activity/detail/:id" element={<ActivityDetailPage />} />
          <Route path="/activities/:id" element={<ActivityDetailPage />} />
          <Route path="/activity/:id" element={<ActivityDetailPage />} />
          <Route path="/activities/book/:id" element={<ActivityBookingPage />} />
          <Route path="/activities/book" element={<ActivityBookingPage />} />
          <Route path="/activity/book/:id" element={<ActivityBookingPage />} />
          <Route path="/activity/book" element={<ActivityBookingPage />} />
          <Route path="/activities/:id/book" element={<ActivityBookingPage />} />
          <Route path="/activity/:id/book" element={<ActivityBookingPage />} />
          <Route path="/activity/booking" element={<ActivityBookingPage />} />
          <Route path="/activities/booking" element={<ActivityBookingPage />} />
          <Route path="/activities/category/:categoryName" element={<ActivityCategoryPage />} />
          <Route path="/activities/category/:category" element={<ActivityCategoryPage />} />
          <Route path="/activity/category/:categoryName" element={<ActivityCategoryPage />} />
          <Route path="/activity/category/:category" element={<ActivityCategoryPage />} />
          <Route path="/activities/confirmation" element={<ActivityConfirmationPage />} />
          <Route path="/activity/confirmation" element={<ActivityConfirmationPage />} />
          <Route path="/activities/all" element={<AllActivities />} />
          <Route path="/activities/explore" element={<ExploreActivities />} />
          <Route path="/activities/slider" element={<ActivityHeroSlider />} />
        </Route>
        <Route path="/cityspaceplus" element={<Page title="CitySpace Plus" />} />
        <Route path="/page" element={<Page title="Page" />} />

       
       



        {/* Dining Routes */}
        <Route path="/dining" element={<Diningexperience />} />
        <Route path="/Diningexperience" element={<Diningexperience />} />
        <Route path="/dining/hero-slider" element={<DiningHeroSlider />} />
        <Route path="/dining-hero-slider" element={<DiningHeroSlider />} />
        <Route path="/dining/slider" element={<DiningHeroSlider />} />
        <Route path="/dining/:slug/book" element={<DiningBooking />} />
        <Route path="/dining/:slug/booking" element={<DiningBooking />} />
        <Route path="/dining/book/:slug" element={<DiningBooking />} />
        <Route path="/dining/:slug" element={<Diningdetail />} />

        {/* Events Routes */}
        <Route element={<EventLayout />}>
          <Route path="/events" element={<Eventscreen />} />
          <Route path="/booking" element={<EventBookingPage />} />
          <Route path="/events/booking" element={<EventBookingPage />} />
          <Route path="/events/eventsbooking" element={<EventBookingPage />} />
          <Route path="/event-booking" element={<EventBookingPage />} />
          <Route path="/experience" element={<EventBookingPage />} />
          <Route path="/experience/:id" element={<EventBookingPage />} />
          <Route path="/details" element={<EventBookingPage />} />
          <Route path="/details/:id" element={<EventBookingPage />} />
          <Route path="/date-time" element={<BookingPage />} />
          <Route path="/tickets" element={<BookingPage />} />
          <Route path="/guestcount" element={<BookingPage />} />
          <Route path="/screen2" element={<BookingPage />} />
          <Route path="/summary" element={<BookingSummary />} />
          <Route path="/bookingsummary" element={<BookingSummary />} />
          <Route path="/payment" element={<MainPaymentPage />} />
          <Route path="/payments" element={<MainPaymentPage />} />
          <Route path="/events/payment" element={<PaymentPage />} />
          <Route path="/event-payment" element={<PaymentPage />} />
          <Route path="/confirmation" element={<ConfirmationPage />} />
          <Route path="/screen4" element={<ConfirmationPage />} />
          <Route path="/events/cancellation" element={<CancellationPage />} />
          <Route path="/events/cancelation" element={<CancellationPage />} />
          <Route path="/cancellation-refunds" element={<CancellationPage />} />
          <Route path="/cancel-booking" element={<CancellationPage />} />
          <Route path="/my-bookings" element={<MyBookingsPage />} />
          <Route path="/bookings" element={<MyBookingsPage />} />
          <Route path="/events/my-bookings" element={<MyBookingsPage />} />
          <Route path="/events/navaratri" element={<TopNavaratriEvents />} />
          <Route path="/events/top-navaratri-events" element={<TopNavaratriEvents />} />
          <Route path="/events/venues" element={<NearbyVenuesDetail />} />
          <Route path="/events/nearby-venues" element={<NearbyVenuesDetail />} />
          <Route path="/events/all" element={<AllEventsPage />} />
          <Route path="/events/all-events" element={<AllEventsPage />} />
          <Route path="/matches" element={<AllEventsPage />} />
          <Route path="/events/section" element={<AllEventsSection />} />
          <Route path="/events-section" element={<AllEventsSection />} />
          <Route path="/events/explore" element={<ExploreEventsCircleLayout />} />
          <Route path="/explore-events" element={<ExploreEventsCircleLayout />} />
          <Route path="/explore" element={<ExploreEventsCircleLayout />} />
          <Route path="/events/hero" element={<EventHeroBanner />} />
          <Route path="/events-hero" element={<EventHeroBanner />} />
          <Route path="/events/music" element={<FeaturedMusicEvents />} />
          <Route path="/events/musics" element={<FeaturedMusicEvents />} />
          <Route path="/events/conferences" element={<FeaturedConferenceEvents />} />
          <Route path="/events/conference" element={<FeaturedConferenceEvents />} />
          <Route path="/events/fitness" element={<FeaturedFitnessEvents />} />
          <Route path="/events/screenings" element={<FeaturedScreeningEvents />} />
          <Route path="/events/screening" element={<FeaturedScreeningEvents />} />
          <Route path="/events/mixers" element={<FeaturedMixerEvents />} />
          <Route path="/events/social-mixers" element={<FeaturedMixerEvents />} />
          <Route path="/events/social-mixer" element={<FeaturedMixerEvents />} />
          <Route path="/events/food" element={<FeaturedFoodEvents />} />
          <Route path="/events/food-and-drinks" element={<FeaturedFoodEvents />} />
          <Route path="/events/nightlife" element={<FeaturedNightlifeEvents />} />
          <Route path="/events/comedy" element={<FeaturedComedyEvents />} />
          <Route path="/events/sports" element={<FeaturedSportsEvents />} />
          <Route path="/events/sport" element={<FeaturedSportsEvents />} />
          <Route path="/events/theatre" element={<FeaturedTheatreEvents />} />
          <Route path="/events/theatres" element={<FeaturedTheatreEvents />} />
          <Route path="/events/theatre-performance" element={<FeaturedTheatreEvents />} />
          <Route path="/events/theatre-performances" element={<FeaturedTheatreEvents />} />
          <Route path="/events/performances" element={<FeaturedPerformanceEvents />} />
          <Route path="/events/performance" element={<FeaturedPerformanceEvents />} />
          <Route path="/events/fairs" element={<FeaturedFairsEvents />} />
          <Route path="/events/fests" element={<FeaturedFairsEvents />} />
          <Route path="/events/fests-and-fairs" element={<FeaturedFairsEvents />} />
          <Route path="/events/openMics" element={<FeaturedOpenMicsEvents />} />
          <Route path="/events/open-mics" element={<FeaturedOpenMicsEvents />} />
          <Route path="/artists/:id" element={<ArtistDetail />} />
          <Route path="/artist/:id" element={<ArtistDetail />} />
          <Route path="/filter" element={<Eventscreen />} />
          <Route path="/filter/:category" element={<Eventscreen />} />
          <Route path="/events/category/:category" element={<Eventscreen />} />
          <Route path="/events/:id/ticket-booking" element={<EventBooking />} />
          <Route path="/events/:id/select-tickets" element={<EventBooking />} />
          <Route path="/events/ticket-booking" element={<EventBooking />} />
          <Route path="/event-ticket-booking" element={<EventBooking />} />
          <Route path="/events/:id/book" element={<EventBookingPage />} />
          <Route path="/events/:id" element={<Eventdetails />} />
          <Route path="/Eventdetails" element={<Eventdetails />} />
        </Route>
        
        {/* Store Routes */}
        <Route path="/stores" element={<Store />} />
        <Route path="/store" element={<Store />} />
        <Route path="/store/:id" element={<StoreDetail />} />
        <Route path="/store-category/:category" element={<CategoryList />} />
        <Route path="/store/search" element={<SearchResults />} />
        <Route path="/checkout" element={<Checkout />} />

        {/* Support, Safety & Partner Info Routes */}
        <Route path="/help-centre" element={<HelpCenter />} />
        <Route path="/help-center" element={<HelpCenter />} />
        <Route path="/contact-us" element={<Page title="Contact Us" />} />
        <Route path="/contact" element={<Page title="Contact Us" />} />
        <Route path="/safety" element={<Page title="Safety" />} />
        <Route path="/list-your-event" element={<Page title="List Your Event" />} />
        <Route path="/list-your-restaurant" element={<Page title="List Your Restaurant" />} />
        <Route path="/add-your-store" element={<Page title="Add Your Store" />} />
        <Route path="/partner-with-us" element={<Page title="Partner With Us" />} />

        {/* Play Routes */}
        <Route path="/play" element={<Playscreen />} />
        <Route path="/playscreen" element={<Playscreen />} />
        <Route path="/play/venues" element={<PlayVenuesPage />} />
        <Route path="/play-venues" element={<PlayVenuesPage />} />
        <Route path="/venues" element={<PlayVenuesPage />} />
        <Route path="/play/venue/:id" element={<PlayVenueDetail />} />
        <Route path="/venues/:id" element={<PlayVenueDetail />} />
        <Route path="/venue/:id" element={<PlayVenueDetail />} />
        <Route path="/play/venue/:id/reviews" element={<PlayVenueReviewsPage />} />
        <Route path="/venue/:id/reviews" element={<PlayVenueReviewsPage />} />
        <Route path="/play/booking" element={<PlayBookingPage />} />
        <Route path="/play-booking" element={<PlayBookingPage />} />
        <Route path="/play/my-bookings" element={<MyBookingsPage bookingType="play" />} />
        <Route path="/play/payment" element={<PlayPaymentPage />} />
        <Route path="/play-payment" element={<PlayPaymentPage />} />
        <Route path="/play/confirmation" element={<PlayConfirmationPage />} />
        <Route path="/play-confirmation" element={<PlayConfirmationPage />} />
        <Route path="/play/sports" element={<ExploreSports />} />
        <Route path="/play/explore-sports" element={<ExploreSports />} />
        <Route path="/sports" element={<ExploreSports />} />
        <Route path="/explore-sports" element={<ExploreSports />} />
        <Route path="/sporting-events/:id" element={<SportingEventDetail />} />
        <Route path="/sporting-events/:id/tickets" element={<SportingEventTicketSelect />} />
        <Route path="/sporting-events/:id/invoice" element={<SportingEventInvoice />} />

        {/* Fallback */}
        <Route path="*" element={<Navigate to="/home" replace />} />
      </Routes>
      <ToastContainer position="top-right" autoClose={4000} theme="colored" />
    </LocationProvider>
  );
}
